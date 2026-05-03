package com.exam.online.repository;

import com.exam.online.model.StudentAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentAnswerRepository extends JpaRepository<StudentAnswer, Long> {
    List<StudentAnswer> findByStudentIdAndTestId(Long studentId, Long testId);
    List<StudentAnswer> findByTestId(Long testId);
    List<StudentAnswer> findByStudentId(Long studentId);
}
