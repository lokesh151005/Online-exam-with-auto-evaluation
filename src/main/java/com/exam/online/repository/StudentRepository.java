package com.exam.online.repository;

import com.exam.online.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByRollNo(String rollNo);
    Optional<Student> findByRollNoAndPassword(String rollNo, String password);
    Optional<Student> findByRollNoAndNameIgnoreCase(String rollNo, String name);
    boolean existsByRollNo(String rollNo);
    List<Student> findAll();
}
