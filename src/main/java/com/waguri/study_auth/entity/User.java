package com.waguri.study_auth.entity;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@Table(name = "users")
@Entity

public class User implements UserDetails {

     @Id @GeneratedValue
     private Integer id;

     @Column(length = 100, unique = true)
     private String username;

     @Column(length = 100, unique =  true)
     @Email
     private String email;

     @Column(length = 100)
     private String password;
     
     @Enumerated(EnumType.STRING)
     private Role role;  

     @OneToMany(mappedBy = "user")
     private List<Token> token;

     @Column(name = "is_verified")
     @Builder.Default
     private boolean isVerified = false;

     private Provider provider;

     // UserDetails methods
     @Override
     public boolean isCredentialsNonExpired() {
          return true;
     }

     @Override
     public boolean isAccountNonExpired() {
          return true;
     }

     @Override
     public boolean isEnabled() {
          return true;
     }

     @Override
     public boolean isAccountNonLocked() {
          return true;
     }

     @Override
     public Collection<? extends GrantedAuthority> getAuthorities() {
          return role.gAuthorities();
     }
}
