package com.waguri.study_auth.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.waguri.study_auth.config.JwtService;
import com.waguri.study_auth.dto.AuthDto;
import com.waguri.study_auth.entity.Provider;
import com.waguri.study_auth.entity.Token;
import com.waguri.study_auth.entity.User;
import com.waguri.study_auth.repository.TokenRepository;
import com.waguri.study_auth.repository.UserRepository;

import jakarta.validation.constraints.Email;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
     private final TokenRepository tokenRepository;
     private final UserRepository userRepository;
     private final JwtService jwtService;
     private final PasswordEncoder passwordEncoder;
     private final ValidationService validationService;
     private final EmailService emailService;


     public void register(AuthDto.registerReq req){
          validationService.validate(req);
          if (userRepository.existsByEmail(req.getEmail())) {
               throw new DataIntegrityViolationException("Email already exists");
          }
          User user = User.builder()
          .email(req.getEmail())
          .password(passwordEncoder.encode(req.getPassword()))
          .username(req.getUsername())
          .role(req.getRole())
          .provider(Provider.GMAIL)
          .build(); 
     

          try {
               userRepository.save(user);
          } catch (DataIntegrityViolationException e) {
               throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already exists");
          }

          // Send verification email
          String token = jwtService.generateTimeToken(user);

          System.out.println("token: " + token);

          emailService.sendEmail(  
               req.getEmail(),
               "Thank you for registering! Please verify your email to complete the registration.\n",
               "http://localhost:8080/auth/verify?email=" + user.getEmail() + "&token=" + token
          );
     }

     public AuthDto.loginRes login(AuthDto.loginReq req){
          validationService.validate(req);
          User  user  =  userRepository.findByEmail(req.getEmail()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
          if (user.isVerified() == false) {
               throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email not verified");
     
          }
          if(!passwordEncoder.matches(req.getPassword(), user.getPassword())){
               throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid password");
          }

          String token = jwtService.generateToken(user);
          String refreshToken = jwtService.generateRefreshToken(user);
          saveToken(user, token);

          return AuthDto.loginRes.builder()
          .token(token)
          .refreshToken(refreshToken)
          .build();
     }

     private void saveToken(User user, String token){
          Token tokenEntity  = Token.builder()
          .user(user)
          .token(token)
          .build();

          tokenRepository.save(tokenEntity);
     }

     public void deleteAccount(Integer id) {
          User user = userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
          userRepository.delete(user);
          tokenRepository.deleteAllByUser(user);

     }

     public void verifyEmail(@Email String email, String token) {
          User user = userRepository.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
          if (!jwtService.isTokenValid(token, user)) {
               throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
               
          }

          user.setVerified(true);
          userRepository.save(user);
     }

     public void forgotPassword(@Email String email){
          User user  =  userRepository.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"user not found"));
          String resetLink = "http://localhost:8080/auth/reset-password?email=" + email + "&token=" + jwtService.generateTimeToken(user);

          emailService.sendEmail(
               email,
               "Click the link below to reset your password.\n",
               resetLink
          );
     }

     public void resetPassword(AuthDto.resetPasswordReq req,  String email, String token) {
          User user = userRepository.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
          if (!jwtService.isTokenValid(token, user)) {
               throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
          }


          if (req.getNewpassword() == null || req.getNewpassword().isEmpty()) {
               throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password cannot be empty");
          }

          user.setPassword(passwordEncoder.encode(req.getNewpassword()));
          userRepository.save(user);
          
     }




}
