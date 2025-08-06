package com.waguri.study_auth.dto;

import com.waguri.study_auth.entity.Role;
import com.waguri.study_auth.validation.ValidationRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class AuthDto {
     @Data
     @Builder
     @AllArgsConstructor
     @NoArgsConstructor
     public static class registerReq{

          @NotEmpty
          @Size(max = 100)
          @Email
          private String email;

          @NotEmpty
          @Size(max = 100)
          private String username;

          @NotEmpty
          @Size(max = 100)
          private String password;


          @NotNull
          @ValidationRole
          private Role role;
     }

     @Data
     @Builder
     @AllArgsConstructor
     @NoArgsConstructor
     public static class loginReq{

          @NotEmpty
          @Size(max = 100)
          @Email
          private String email;

          @NotEmpty
          @Size(max = 100)
          private String password;
     }

     @Data
     @AllArgsConstructor
     @NoArgsConstructor
     @Builder
     public static class loginRes{
          private String token;
          private String refreshToken;
     }

     @Data
     @Builder
     @AllArgsConstructor
     @NoArgsConstructor
     public static class resetPasswordReq {
          @NotEmpty
          @Size(max = 100)
          private String newpassword;
     }
     
}
