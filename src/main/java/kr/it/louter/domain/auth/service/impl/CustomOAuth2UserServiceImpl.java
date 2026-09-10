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
            throw new OAuth2AuthenticationException("google_email_not_verified");
        }

        List<User> subjectUsers = userRepository
                .findAllByGoogleSubjectOrRecoveryGoogleSubject(googleSubject, googleSubject);

        if (subjectUsers.size() > 1) {
            throw new OAuth2AuthenticationException("google_identity_conflict");
        }

        if (subjectUsers.size() == 1) {
            return new CustomOAuth2User(oauthUser, subjectUsers.getFirst());
        }

        List<User> emailUsers = userRepository
                        .findAllByUserEmailIgnoreCaseOrRecoveryEmailIgnoreCase(googleEmail, googleEmail);

        if (emailUsers.size() > 1) {
            throw new OAuth2AuthenticationException("email_identity_conflict");
        }

        if (emailUsers.size() == 1) {
            User existingUser = emailUsers.getFirst();
            boolean primaryEmailMatched = existingUser.getUserEmail().equalsIgnoreCase(googleEmail);
            boolean recoveryEmailMatched = existingUser.getRecoveryEmail() != null
                    && existingUser.getRecoveryEmail().equalsIgnoreCase(googleEmail);

            if (primaryEmailMatched) {
                if (existingUser.getUserProvider() == Provider.SELF) {
                    throw new OAuth2AuthenticationException("email_already_exists");
                }
                bindPrimaryGoogleSubject(existingUser, googleSubject);
            } else if (recoveryEmailMatched) {
                bindRecoveryGoogleSubject(existingUser, googleSubject);
            } else {
                throw new OAuth2AuthenticationException("email_identity_conflict");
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
            throw new OAuth2AuthenticationException("google_identity_mismatch");
        }

        user.setGoogleSubject(googleSubject);
        userRepository.saveAndFlush(user);
    }

    private void bindRecoveryGoogleSubject(User user, String googleSubject) {
        if (user.getRecoveryGoogleSubject() != null && !user.getRecoveryGoogleSubject().equals(googleSubject)) {
            throw new OAuth2AuthenticationException("recovery_google_identity_mismatch");
        }

        user.setRecoveryGoogleSubject(googleSubject);
        userRepository.saveAndFlush(user);
    }

    private String normalizeSubject(Object value) {
        if (value == null || String.valueOf(value).isBlank()) {
            throw new OAuth2AuthenticationException("google_subject_missing");
        }

        return String.valueOf(value);
    }

    private boolean isGoogleEmailVerified(Object value) {
        return Boolean.TRUE.equals(value) || "true".equalsIgnoreCase(String.valueOf(value));
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new OAuth2AuthenticationException("google_email_missing");
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }
}
