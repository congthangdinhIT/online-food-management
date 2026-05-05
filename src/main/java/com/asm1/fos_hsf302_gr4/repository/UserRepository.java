package com.asm1.fos_hsf302_gr4.repository;

import com.asm1.fos_hsf302_gr4.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    User findByEmail(String email);
    Page<User> findByFullNameContaining(String keyword, Pageable pageable);
    Page<User> findByEmailContaining(String keyword, Pageable pageable);
    Page<User> findByPhoneContaining(String keyword, Pageable pageable);
}