package com.waguri.study_auth.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.waguri.study_auth.entity.Role;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class UserDto {
     @Data
     @AllArgsConstructor
     @NoArgsConstructor
     @Builder
     public static class ChangePassword {
          @NotNull
          @JsonIgnore
          private Integer id;

          @NotEmpty
          @Size(max = 100 )
          private String currentPassword;

          @NotEmpty
          @Size(max = 100 )
          private String newPassword;

          @NotEmpty
          @Size(max = 100 )
          private String confirmationPassword;
          
     }
     
     @Data
     @AllArgsConstructor
     @NoArgsConstructor
     @Builder
     public static class UserRes{
          private Integer id;
          private String username;
          private String email;
          private Role role;
          private boolean isVerified; 
     }

     @Data
     @AllArgsConstructor
     @NoArgsConstructor
     @Builder
     public static class updateProfilReq{
          @NotEmpty
          @Size(max = 100)
          private String username;
}

}
