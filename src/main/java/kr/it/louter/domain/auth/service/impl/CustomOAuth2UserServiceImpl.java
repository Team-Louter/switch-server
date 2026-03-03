package kr.it.louter.domain.auth.service.impl;

import kr.it.louter.domain.auth.data.CustomOAuth2User;
import kr.it.louter.domain.auth.entity.Provider;
import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.auth.service.CustomOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class CustomOAuth2UserServiceImpl extends DefaultOAuth2UserService implements CustomOAuth2UserService {
    private final UserRepository userRepository;
    String defaultProfileImg = "https://louter.site/files/download/edb5a897-c08f-43b7-82d2-7c88f40f2fac.png";

    public CustomOAuth2UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        OAuth2User oAuth2User = super.loadUser(userRequest);
        Map<String, Object> attributes = oAuth2User.getAttributes();

        String userEmail = (String) attributes.get("email");
        User user = userRepository.findByUserEmail(userEmail)
                .orElseGet(() -> userRepository.save(
                        User.builder()
                                .userEmail(userEmail)
                                .userProvider(Provider.GOOGLE)
                                .profileImageUrl(defaultProfileImg)
                                .isRegistered(false)
                                .build()
                ));
        return new CustomOAuth2User(oAuth2User, user);
    }
}
