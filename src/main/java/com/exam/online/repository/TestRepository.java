package com.exam.online.repository;

import com.exam.online.model.Test;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TestRepository extends JpaRepository<Test, Long> {
    Optional<Test> findByTestCode(String testCode);
    List<Test> findByTeacherId(Long teacherId);
    List<Test> findByTeacherIdAndIsActiveTrue(Long teacherId);
    boolean existsByTestCode(String testCode);
}
