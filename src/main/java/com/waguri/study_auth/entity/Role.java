package com.waguri.study_auth.entity;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import static com.waguri.study_auth.entity.Permission.*;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum Role {
     USER(Collections.emptySet()),
     ADMIN(Set.of(ADMIN_CREATE,ADMIN_READ, ADMIN_UPDATE, ADMIN_DELETE));

     @Getter
     private final Set<Permission> permissions;

     public List<SimpleGrantedAuthority> gAuthorities(){
          var authority = getPermissions()
               .stream()
               .map(p -> new SimpleGrantedAuthority(p.getPermission()))
               .collect(Collectors.toList());
     authority.add(new SimpleGrantedAuthority("ROLE_" + this.name()));
          return authority;
     }
}


