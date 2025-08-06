package com.waguri.study_auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.waguri.study_auth.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class ApplicationConfiguration {

     private final UserRepository userRepository;
     
     @Bean
     public UserDetailsService userDetailsService() {
          return u -> userRepository
               .findByEmail(u)
               .orElseThrow(() -> new RuntimeException("User not found with email: " + u));
     }

     @Bean
     public AuthenticationProvider authenticationProvider(UserDetailsService userDetailsService) {
          DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
          provider.setUserDetailsService(userDetailsService);
          provider.setPasswordEncoder(passwordEncoder());
          return provider;
     }

     @Bean
     public PasswordEncoder passwordEncoder() {
          return new BCryptPasswordEncoder();
     }

     @Bean
     public AuditorAware<Integer> auditorAware() {
         return new AuditAwareApplication();
     }

  

}