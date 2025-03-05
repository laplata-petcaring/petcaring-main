package com.example.petcaring.user.repository;

import com.example.petcaring.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    // 아이디로 회원 정보 조회 (select * from member_table where member_email=?)
    Optional<User> findByuserId(String userId);
    Optional<User> findByuserTel(String userTel);
    Optional<User> findByuserEmail(String userEmail);
    Optional<User> findBynickName(String nickName);

    Optional<User> findByUserName (String username);
}
