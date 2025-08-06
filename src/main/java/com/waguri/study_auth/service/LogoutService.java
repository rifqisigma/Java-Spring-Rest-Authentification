package com.waguri.study_auth.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.LogoutHandler;

import org.springframework.stereotype.Service;

import com.waguri.study_auth.repository.TokenRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service

public class LogoutService implements LogoutHandler {
     private final TokenRepository tokenRepository;

     @Override
     public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
         String authorizationHeader = request.getHeader("Authorization");
          String jwt;
          if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
               jwt = authorizationHeader.substring(7);
          } else {
               return;
          }

          if (jwt != null) {
             var token = tokenRepository.findByToken(jwt).orElse(null);
             if (token != null) {
               token.setRevoked(true);
               token.setExpired(true);
               tokenRepository.save(token);

               SecurityContextHolder.clearContext();
             }
          }
     }
}
