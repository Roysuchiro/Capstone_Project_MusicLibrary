package com.example.musiclibrary.admin.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.musiclibrary.admin.model.Admin;

public interface AdminRepository extends JpaRepository<Admin, Integer> {

    Optional<Admin> findByUserName(String username);

    boolean existsByUserName(String username);
}
