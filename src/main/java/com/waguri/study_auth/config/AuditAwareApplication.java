package com.waguri.study_auth.config;

import java.util.Optional;

import org.springframework.data.domain.AuditorAware;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.waguri.study_auth.entity.User;



public class AuditAwareApplication implements AuditorAware<Integer> {

     @Override
     @NonNull
     public Optional<Integer> getCurrentAuditor() {
          Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
          if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
               return Optional.of(0);
          }
          User user = (User) authentication.getPrincipal();
          return Optional.of(user.getId());
     }

 
}
