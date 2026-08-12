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
        OAuth2User oAuth2User = super.loadUser(userRequest);
        Map<String, Object> attributes = oAuth2User.getAttributes();
        String userEmail = (String) attributes.get("email");

        User user = userRepository.findByUserEmail(userEmail)
                .map(existingUser -> {
                    if (existingUser.getUserProvider() == Provider.SELF) {
                        throw new OAuth2AuthenticationException("email_already_exists");
                    }
                    return existingUser;
                })
                .orElseGet(() -> {
                    User newUser = userRepository.save(
                            User.builder()
                                    .userEmail(userEmail)
                                    .userProvider(Provider.GOOGLE)
                                    .profileImageUrl(awsS3Properties.getS3().getDefaultProfileKey())
                                    .role(Role.STUDENT)
                                    .isRegistered(false)
                                    .build()
                    );
                    ProfileUserEquipped equipped = ProfileUserEquipped.builder()
                            .user(newUser)
                            .build();
                    profileUserEquippedRepository.save(equipped);
                    return newUser;
                });
        return new CustomOAuth2User(oAuth2User, user);
    }
}
