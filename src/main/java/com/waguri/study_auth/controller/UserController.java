package com.waguri.study_auth.controller;

import org.springframework.web.bind.annotation.RestController;

import com.waguri.study_auth.dto.UserDto;
import com.waguri.study_auth.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
     
     private final UserService userService;

     @GetMapping("/me")
     public ResponseEntity<UserDto.UserRes> me(HttpServletRequest request) {
          UserDto.UserRes user = userService.me(request);
          return ResponseEntity.ok(user);
     }

     @PatchMapping("/change-password")
     public ResponseEntity<String> changePassword(@RequestBody UserDto.ChangePassword reqBody, HttpServletRequest reqHeader) {
          userService.changePassword(reqBody, reqHeader);
          return ResponseEntity.ok("Password changed successfully");
     }

     @PatchMapping("/update-profile")
     public ResponseEntity<String> updateProfile(@RequestBody UserDto.updateProfilReq reqBody, HttpServletRequest reqHeader) {
          userService.updateProfil(reqBody, reqHeader);
          return ResponseEntity.ok("Profile updated successfully");
     }
     
}
