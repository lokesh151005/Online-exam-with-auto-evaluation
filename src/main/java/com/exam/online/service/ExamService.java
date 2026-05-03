package com.exam.online.service;

import com.exam.online.model.Question;
import com.exam.online.model.Student;
import com.exam.online.model.StudentAnswer;
import com.exam.online.model.Test;
import com.exam.online.repository.QuestionRepository;
import com.exam.online.repository.StudentAnswerRepository;
import com.exam.online.repository.StudentRepository;
import com.exam.online.repository.TestRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ExamService {

    private final StudentRepository studentRepository;
    private final QuestionRepository questionRepository;
    private final TestRepository testRepository;
    private final StudentAnswerRepository studentAnswerRepository;

    public ExamService(StudentRepository studentRepository, QuestionRepository questionRepository,
                       TestRepository testRepository, StudentAnswerRepository studentAnswerRepository) {
        this.studentRepository = studentRepository;
        this.questionRepository = questionRepository;
        this.testRepository = testRepository;
        this.studentAnswerRepository = studentAnswerRepository;
    }

    public boolean registerStudent(String rollNo, String name, String password) {
        if (studentRepository.existsByRollNo(rollNo)) {
            return false;
        }
        studentRepository.save(new Student(rollNo, name, password));
        return true;
    }

    public Optional<Student> loginStudent(String rollNo, String password) {
        return studentRepository.findByRollNoAndPassword(rollNo, password);
    }

    public Optional<Student> getStudentByRollNo(String rollNo) {
        return studentRepository.findByRollNo(rollNo);
    }

    public List<Question> getTestQuestions(Long testId) {
        return questionRepository.findByTestId(testId);
    }

    public Optional<Test> getTestByCode(String testCode) {
        return testRepository.findByTestCode(testCode);
    }

    public void saveStudentAnswers(Long studentId, Long testId, Map<String, String> answers) {
        List<Question> questions = questionRepository.findByTestId(testId);
        for (Question question : questions) {
            String key = "q_" + question.getId();
            String selected = answers.getOrDefault(key, "Not Answered");
            StudentAnswer studentAnswer = new StudentAnswer(studentId, testId, question.getId(), selected);
            studentAnswer.setIsCorrect(question.getCorrectOption().equalsIgnoreCase(selected));
            studentAnswerRepository.save(studentAnswer);
        }
    }

    public ResultSummary evaluateTest(Long studentId, Long testId) {
        List<StudentAnswer> answers = studentAnswerRepository.findByStudentIdAndTestId(studentId, testId);
        List<Question> questions = questionRepository.findByTestId(testId);
        List<QuestionFeedback> feedbackList = new ArrayList<>();
        int score = 0;

        for (Question question : questions) {
            StudentAnswer studentAnswer = answers.stream()
                    .filter(a -> a.getQuestionId().equals(question.getId()))
                    .findFirst()
                    .orElse(new StudentAnswer(studentId, testId, question.getId(), "Not Answered"));

            boolean correct = question.getCorrectOption().equalsIgnoreCase(studentAnswer.getSelectedAnswer());
            if (correct) {
                score++;
            }
            feedbackList.add(new QuestionFeedback(question, studentAnswer.getSelectedAnswer(), correct));
        }
        return new ResultSummary(score, questions.size(), feedbackList);
    }

    public ResultSummary evaluate(Map<String, String> answers) {
        List<Question> questions = questionRepository.findAll();
        List<QuestionFeedback> feedbackList = new ArrayList<>();
        int score = 0;

        for (Question question : questions) {
            String key = "q_" + question.getId();
            String selected = answers.getOrDefault(key, "Not Answered");
            boolean correct = question.getCorrectOption().equalsIgnoreCase(selected);
            if (correct) {
                score++;
            }
            feedbackList.add(new QuestionFeedback(question, selected, correct));
        }
        return new ResultSummary(score, questions.size(), feedbackList);
    }

    public record QuestionFeedback(Question question, String selectedOption, boolean correct) {
    }

    public record ResultSummary(int score, int total, List<QuestionFeedback> feedback) {
    }
}

