package com.exam.online.repository;

import com.exam.online.model.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByEmail(String email);
    Optional<Teacher> findByEmailAndPassword(String email, String password);
    boolean existsByEmail(String email);
}
