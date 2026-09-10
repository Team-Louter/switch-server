package kr.it.louter.domain.auth.service.impl;

import kr.it.louter.domain.auth.data.CustomOAuth2User;
import kr.it.louter.domain.auth.entity.Provider;
import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.SocialAccountLoginException;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.auth.service.CustomOAuth2UserService;
import kr.it.louter.global.properties.AwsS3Properties;
import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import kr.it.louter.domain.profile.repository.ProfileUserEquippedRepository;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class CustomOAuth2UserServiceImpl extends DefaultOAuth2UserService implements CustomOAuth2UserService {
    private final UserRepository userRepository;
    private final ProfileUserEquippedRepository profileUserEquippedRepository;
    String defaultProfileImg = "https://api.louter.site/files/download/67f96f60-ba6e-4e5a-add0-e117e6e56f9f.png";
    private final AwsS3Properties awsS3Properties;

    public CustomOAuth2UserServiceImpl(
            UserRepository userRepository,
            ProfileUserEquippedRepository profileUserEquippedRepository,
            AwsS3Properties awsS3Properties
    ) {
        this.userRepository = userRepository;
        this.profileUserEquippedRepository = profileUserEquippedRepository;
        this.awsS3Properties = awsS3Properties;
    }

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauthUser = super.loadUser(userRequest);
        Map<String, Object> attributes = oauthUser.getAttributes();
        String googleEmail = normalizeEmail((String) attributes.get("email"));
        String googleSubject = normalizeSubject(attributes.get("sub"));

        if (!isGoogleEmailVerified(attributes.get("email_verified"))) {
            throw oauthException(
                    "google_email_not_verified",
                    "Google 이메일 인증이 완료되지 않았습니다."
            );
        }

        List<User> subjectUsers = userRepository
                .findAllByGoogleSubjectOrRecoveryGoogleSubject(googleSubject, googleSubject);

        if (subjectUsers.size() > 1) {
            throw oauthException("google_identity_conflict", "동일한 Google 계정에 연결된 사용자가 여러 명입니다.");
        }

        if (subjectUsers.size() == 1) {
            return new CustomOAuth2User(oauthUser, subjectUsers.getFirst());
        }

        List<User> emailUsers = userRepository
                        .findAllByUserEmailIgnoreCaseOrRecoveryEmailIgnoreCase(googleEmail, googleEmail);

        if (emailUsers.size() > 1) {
            throw oauthException("email_identity_conflict", "동일한 이메일에 연결된 사용자가 여러 명입니다.");
        }

        if (emailUsers.size() == 1) {
            User existingUser = emailUsers.getFirst();
            boolean primaryEmailMatched = existingUser.getUserEmail().equalsIgnoreCase(googleEmail);
            boolean recoveryEmailMatched = existingUser.getRecoveryEmail() != null
                    && existingUser.getRecoveryEmail().equalsIgnoreCase(googleEmail);

            if (primaryEmailMatched) {
                if (existingUser.getUserProvider() == Provider.SELF) {
                    throw oauthException("email_already_exists", "이미 자체 로그인 계정에서 사용 중인 이메일입니다.");
                }
                bindPrimaryGoogleSubject(existingUser, googleSubject);
            } else if (recoveryEmailMatched) {
                bindRecoveryGoogleSubject(existingUser, googleSubject);
            } else {
                throw oauthException("email_identity_conflict", "Google 계정 이메일과 연결된 사용자 정보를 확인할 수 없습니다.");
            }

            return new CustomOAuth2User(oauthUser, existingUser);
        }

        User newUser = userRepository.save(
                User.builder()
                        .userEmail(googleEmail)
                        .googleSubject(googleSubject)
                        .userProvider(Provider.GOOGLE)
                        .profileImageUrl(awsS3Properties.getS3().getDefaultProfileKey())
                        .role(Role.STUDENT)
                        .isRegistered(false)
                        .build()
        );

        ProfileUserEquipped equipped = ProfileUserEquipped.builder().user(newUser).build();
        profileUserEquippedRepository.save(equipped);
        return new CustomOAuth2User(oauthUser, newUser);
    }

    private void bindPrimaryGoogleSubject(User user, String googleSubject) {
        if (user.getGoogleSubject() != null && !user.getGoogleSubject().equals(googleSubject)) {
            throw oauthException("google_identity_mismatch", "기존에 연결된 Google 계정과 일치하지 않습니다.");
        }

        user.setGoogleSubject(googleSubject);
        userRepository.saveAndFlush(user);
    }

    private void bindRecoveryGoogleSubject(User user, String googleSubject) {
        if (user.getRecoveryGoogleSubject() != null && !user.getRecoveryGoogleSubject().equals(googleSubject)) {
            throw oauthException("recovery_google_identity_mismatch", "기존에 연결된 복구용 Google 계정과 일치하지 않습니다.");
        }

        user.setRecoveryGoogleSubject(googleSubject);
        userRepository.saveAndFlush(user);
    }

    private String normalizeSubject(Object value) {
        if (value == null || String.valueOf(value).isBlank()) {
            throw oauthException("google_subject_missing", "Google 계정 식별자를 확인할 수 없습니다.");
        }

        return String.valueOf(value);
    }

    private boolean isGoogleEmailVerified(Object value) {
        return Boolean.TRUE.equals(value) || "true".equalsIgnoreCase(String.valueOf(value));
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw oauthException("google_email_missing", "Google 계정 이메일을 확인할 수 없습니다.");
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }

    private OAuth2AuthenticationException oauthException(String errorCode, String message) {
        return new OAuth2AuthenticationException(new OAuth2Error(errorCode), message);
    }
}
