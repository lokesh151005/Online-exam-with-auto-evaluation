package com.exam.online.service;

import com.exam.online.model.Question;
import com.exam.online.model.Teacher;
import com.exam.online.model.Test;
import com.exam.online.repository.QuestionRepository;
import com.exam.online.repository.TeacherRepository;
import com.exam.online.repository.TestRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final TestRepository testRepository;
    private final QuestionRepository questionRepository;

    public TeacherService(TeacherRepository teacherRepository, TestRepository testRepository,
                          QuestionRepository questionRepository) {
        this.teacherRepository = teacherRepository;
        this.testRepository = testRepository;
        this.questionRepository = questionRepository;
    }

    public boolean registerTeacher(String email, String name, String password) {
        if (teacherRepository.existsByEmail(email)) {
            return false;
        }
        teacherRepository.save(new Teacher(email, name, password));
        return true;
    }

    public Optional<Teacher> loginTeacher(String email, String password) {
        return teacherRepository.findByEmailAndPassword(email, password);
    }

    public Optional<Teacher> getTeacherByEmail(String email) {
        return teacherRepository.findByEmail(email);
    }

    public Test createTest(String testName, String description, Long teacherId,
                           LocalDateTime startTime, LocalDateTime endTime) {
        String testCode = generateUniqueTestCode();
        Test test = new Test(testCode, testName, description, teacherId, startTime, endTime);
        return testRepository.save(test);
    }

    public void addQuestionsToTest(Long testId, List<Question> questions) {
        for (Question question : questions) {
            question.setTestId(testId);
            questionRepository.save(question);
        }
        // Update total questions count
        Test test = testRepository.findById(testId).orElse(null);
        if (test != null) {
            int count = questionRepository.countByTestId(testId);
            test.setTotalQuestions(count);
            testRepository.save(test);
        }
    }

    public void addSingleQuestion(Long testId, String questionText, String optionA, String optionB,
                                   String optionC, String optionD, String correctOption, String explanation) {
        Question question = new Question(testId, questionText, optionA, optionB, optionC, optionD,
                correctOption, explanation);
        questionRepository.save(question);

        // Update total questions count
        Test test = testRepository.findById(testId).orElse(null);
        if (test != null) {
            int count = questionRepository.countByTestId(testId);
            test.setTotalQuestions(count);
            testRepository.save(test);
        }
    }

    public List<Test> getTeacherTests(Long teacherId) {
        return testRepository.findByTeacherId(teacherId);
    }

    public Optional<Test> getTestById(Long testId) {
        return testRepository.findById(testId);
    }

    public Optional<Test> getTestByCode(String testCode) {
        return testRepository.findByTestCode(testCode);
    }

    public List<Question> getTestQuestions(Long testId) {
        return questionRepository.findByTestId(testId);
    }

    public void deleteQuestion(Long questionId) {
        questionRepository.deleteById(questionId);
    }

    public void updateTest(Long testId, String testName, String description, LocalDateTime startTime, LocalDateTime endTime) {
        Optional<Test> test = testRepository.findById(testId);
        if (test.isPresent()) {
            Test t = test.get();
            t.setTestName(testName);
            t.setDescription(description);
            t.setStartTime(startTime);
            t.setEndTime(endTime);
            testRepository.save(t);
        }
    }

    public void deactivateTest(Long testId) {
        Optional<Test> test = testRepository.findById(testId);
        if (test.isPresent()) {
            Test t = test.get();
            t.setIsActive(false);
            testRepository.save(t);
        }
    }

    private String generateUniqueTestCode() {
        String code;
        do {
            code = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (testRepository.existsByTestCode(code));
        return code;
    }
}
