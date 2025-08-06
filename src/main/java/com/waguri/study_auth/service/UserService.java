package com.waguri.study_auth.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.waguri.study_auth.config.JwtService;
import com.waguri.study_auth.dto.UserDto;
import com.waguri.study_auth.entity.User;
import com.waguri.study_auth.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class UserService {
     private final UserRepository userRepository;
     private final JwtService jwtService;
     private final ValidationService validationService;
     private final PasswordEncoder passwordEncoder;

     public  UserDto.UserRes me(HttpServletRequest request) {
          String authHeader =  request.getHeader(HttpHeaders.AUTHORIZATION);
          if (authHeader == null || !authHeader.startsWith("Bearer ")) {
               throw new RuntimeException("no token provide");
          }

          String token =  authHeader.substring(7);
          String username = jwtService.extractEmail(token);

          User user  = userRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("username tidak ditemukan"));
          return  UserDto.UserRes.builder()
          .id(user.getId())
          .email(user.getEmail())
          .username(user.getUsername())
          .role(user.getRole())
          .isVerified(user.isVerified())
          .build();
          
     }

     public void changePassword(UserDto.ChangePassword reqBody, HttpServletRequest reqHeader){
          String authHeader =  reqHeader.getHeader(HttpHeaders.AUTHORIZATION);
          if (authHeader == null || !authHeader.startsWith("Bearer ")) {
               throw new RuntimeException("no token provide");
          }
          String token =  authHeader.substring(7);
          Integer id = jwtService.extractUserId(token);

          validationService.validate(reqBody);
          User user  = userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user tidak ada"));

          if (!passwordEncoder.matches(reqBody.getCurrentPassword(), user.getPassword())) {
               throw new  IllegalStateException("Wrong password");
          }

          if (reqBody.getConfirmationPassword() != reqBody.getNewPassword() ) {
               throw new IllegalStateException("New password not match");
          }

          user.setPassword(passwordEncoder.encode(reqBody.getNewPassword()));
          userRepository.save(user);
     }


     public void updateProfil(UserDto.updateProfilReq reqBody, HttpServletRequest reqHeader) {
          String authHeader  =  reqHeader.getHeader(HttpHeaders.AUTHORIZATION);
          if (authHeader ==  null || !authHeader.startsWith("Bearer")) {
               throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No token provided");
          }

          String token = authHeader.substring(7);
          Integer id  =  jwtService.extractUserId(token);

          validationService.validate(reqBody);
          User user =  userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
          user.setUsername(reqBody.getUsername());

          try {
               userRepository.save(user);
          } catch (DataIntegrityViolationException e) {
               throw new ResponseStatusException(HttpStatus.CONFLICT, "username already exists");
          }
     }
}
