package com.waguri.study_auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Table(name = "token")
@Entity
public class Token {
     @Id @GeneratedValue
     public Integer id;

     @Column(columnDefinition = "TEXT")
     public String token;

     @Enumerated(EnumType.STRING)
     @Builder.Default
     public Tokentype tokentype = Tokentype.BEARER;

     public boolean revoked;
     public boolean expired;

     @ManyToOne(fetch = FetchType.LAZY)
     @JoinColumn(name = "user_id")
     private User user;
}
