package com.waguri.study_auth.config;

import java.io.IOException;
import java.util.Optional;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.web.util.UriComponentsBuilder;

import com.waguri.study_auth.entity.Provider;
import com.waguri.study_auth.entity.Role;
import com.waguri.study_auth.entity.Token;
import com.waguri.study_auth.entity.User;
import com.waguri.study_auth.repository.TokenRepository;
import com.waguri.study_auth.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@EnableWebSecurity
@EnableMethodSecurity
@Configuration
@RequiredArgsConstructor
public class SecurityConfiguration {
     private final UserDetailsService userDetailsService;
     private final JwtFilter jwtFilter;
     private final AuthenticationProvider authenticationProvider;
     private final LogoutHandler logouthHandler;
     private final JwtService jwtService;
     private final TokenRepository tokenRepository;
     private final UserRepository userRepository;

     public static final String[] WHITELIST = {
          "/auth/**",
          "/oauth2/**",
          "/login/**",
          "/error"
     };

     @Bean
     public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
          http.csrf(csrf -> csrf.disable())
               .authorizeHttpRequests(req -> req.requestMatchers(WHITELIST)
               .permitAll()
               .anyRequest()
               .authenticated()
               )
               .userDetailsService(userDetailsService)
               .sessionManagement(session ->   session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
               .authenticationProvider(authenticationProvider)
               .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
               .logout(logout -> logout
                    .logoutUrl("/users/logout")
                    .addLogoutHandler(logouthHandler)
                    .logoutSuccessHandler((req, res, auth) -> SecurityContextHolder.clearContext())
               )
               .oauth2Login(oauth -> oauth
               .successHandler(this::oauth2successHandler)
                    .userInfoEndpoint( userinfo -> userinfo
                         .userService(oAuth2UserService())
                    )
               );
          return http.build();

     }

     @Bean
     public OAuth2UserService<OAuth2UserRequest, OAuth2User> oAuth2UserService() {
          return userRequest -> {
               OAuth2UserService<OAuth2UserRequest, OAuth2User> delegate = new DefaultOAuth2UserService();
               OAuth2User oAuth2User = delegate.loadUser(userRequest);

               String email = oAuth2User.getAttribute("email");
               String username = oAuth2User.getAttribute("name");

               userRepository.findByEmail(email).orElse( 
                        userRepository.save(
                              User.builder()
                                   .email(email)
                                   .username(username)
                                   .provider(Provider.GOOGLE)
                                   .role(Role.USER)
                                   .build()
                        )
                    
                    );

               return oAuth2User;
          };
     }


     private void oauth2successHandler(HttpServletRequest request,
                                  HttpServletResponse response,
                                  Authentication authentication) throws IOException {
    OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
    String email = oauth2User.getAttribute("email");

    // Ambil user dari database
    Optional<User> userOptional = userRepository.findByEmail(email);
    if (userOptional.isEmpty()) {
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "User not found");
        return;
    }

    User user = userOptional.get();

    // Generate token
    String token = jwtService.generateToken(user);
    String refreshToken = jwtService.generateRefreshToken(user);

    // Simpan token ke DB kalau kamu pakai sistem revoke
    tokenRepository.save(Token.builder()
        .user(user)
        .token(token)
        .build());

    // ✅ Redirect ke frontend + kirim token
    String redirectUrl = UriComponentsBuilder
        .fromUriString("http://localhost:3000/oauth-success") // ganti ke domain frontend kamu
        .queryParam("token", token)
        .queryParam("refreshToken", refreshToken)
        .build().toUriString();

    response.sendRedirect(redirectUrl);
}

}
