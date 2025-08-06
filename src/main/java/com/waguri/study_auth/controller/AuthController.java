package com.waguri.study_auth.controller;

import org.springframework.web.bind.annotation.RestController;

import com.waguri.study_auth.dto.AuthDto;
import com.waguri.study_auth.service.AuthService;
import lombok.RequiredArgsConstructor;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;



@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
     private final AuthService authService;

     @PostMapping("/login")
     public ResponseEntity<AuthDto.loginRes> login(@RequestBody AuthDto.loginReq login) {
          AuthDto.loginRes response = authService.login(login);
          return ResponseEntity.ok(response);
     }

     @PostMapping("/register")
     public ResponseEntity<Map<String,String>> register(@RequestBody AuthDto.registerReq req) {
         authService.register(req);
         return ResponseEntity.ok(Map.of("message", "Registration successful, please check your email to verify your account"));
     }

     @DeleteMapping("/delete-account")
     public ResponseEntity<Map<String, String>> deleteAccount(@RequestParam(name = "id") String id) {
          authService.deleteAccount(Integer.parseInt(id));
          return ResponseEntity.ok(Map.of("message", "Account deleted successfully"));
     }

     @GetMapping("/verify")
     public ResponseEntity<String> verify(@RequestParam(name = "email") String email, @RequestParam(name = "token") String token) {
          authService.verifyEmail(email, token);
          return ResponseEntity.ok("email successfully verified");
     }

     @PostMapping("/forgot-password")
     public ResponseEntity<Map<String, String>> forgotPassword(@RequestParam(name = "email") String email) {
          authService.forgotPassword(email);
          return ResponseEntity.ok(Map.of("message", "Password reset email sent successfully"));

     }

     @PostMapping("/reset-password")
     public ResponseEntity<Map<String, String>> resetPassword(@RequestBody AuthDto.resetPasswordReq reqBody, @RequestParam(name = "email") String email, @RequestParam(name = "token") String token) {
          authService.resetPassword(reqBody, email, token);
          return ResponseEntity.ok(Map.of("message", "Password reset successfully"));
     }

     @GetMapping("/oauth/success")
     public ResponseEntity<Map<String, String>> oauthSuccess (@RequestParam(name = "token") String token, @RequestParam(name = "refreshToken") String refreshToken) {
          if (refreshToken.isEmpty()  || refreshToken == null) {
               return ResponseEntity.badRequest().body(Map.of("message", "Refresh token is required"));
          }

          if (token.isEmpty() || token == null) {
               return ResponseEntity.badRequest().body(Map.of("message", "Token is required"));
               
          }

          return ResponseEntity.ok(Map.of("message", "OAuth2 login successful", "token", token, "refreshToken", refreshToken));
     }

}