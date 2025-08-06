package com.waguri.study_auth.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.waguri.study_auth.entity.Token;
import com.waguri.study_auth.entity.User;


public interface TokenRepository extends JpaRepository<Token, Integer> {

     @Query(value = "Select t from Token t inner join User u on u.id = t.user.id where  u.id = :id and (t.expired =  false and t.revoked =false)")
     List<Token> findAllValidTokenByUser(Integer id);

     Optional<Token> findByToken(String token);

     Optional<Token> deleteAllByUser(User user);
}
