package com.example.musiclibrary.user.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.musiclibrary.user.model.Users;

@Repository
public interface UsersRepository extends JpaRepository<Users, Integer> {
    Optional<Users> findByUserName(String username);
    boolean existsByUserName(String username);
    boolean existsByUserNameIgnoreCase(String userName);
    boolean existsByEmailIgnoreCase(String email);
    @Query("SELECT u.id FROM Users u WHERE UPPER(u.status) = 'YES'")
    List<Integer> findActiveUserIds();
}


