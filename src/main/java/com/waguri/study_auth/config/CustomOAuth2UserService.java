package com.waguri.study_auth.config;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import com.waguri.study_auth.entity.Provider;
import com.waguri.study_auth.entity.User;
import com.waguri.study_auth.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

private final UserRepository userRepository;

@Override
public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
     OAuth2User oauthUser = new DefaultOAuth2UserService().loadUser(userRequest);

     String email = oauthUser.getAttribute("email");
     String name = oauthUser.getAttribute("name");

     userRepository.findByEmail(email).orElseGet(() -> {
          User user = User.builder()
               .email(email)
               .username(name)
               .provider(Provider.GOOGLE) // GOOGLE
               .build();
          return userRepository.save(user);
     });

     return oauthUser;
}
}