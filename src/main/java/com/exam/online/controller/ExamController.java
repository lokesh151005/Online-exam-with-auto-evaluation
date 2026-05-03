package com.exam.online.controller;

import com.exam.online.model.Question;
import com.exam.online.model.Student;
import com.exam.online.model.Test;
import com.exam.online.service.ExamService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String rollNo,
                           @RequestParam String name,
                           @RequestParam String password,
                           Model model) {
        if (rollNo.trim().isEmpty() || name.trim().isEmpty() || password.trim().isEmpty()) {
            model.addAttribute("error", "All fields are required.");
            return "register";
        }

        boolean registered = examService.registerStudent(rollNo.trim(), name.trim(), password.trim());
        if (!registered) {
            model.addAttribute("error", "Roll number already exists. Please log in.");
            return "register";
        }
        model.addAttribute("success", "Registration successful! Please log in.");
        return "login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String rollNo,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        Optional<Student> student = examService.loginStudent(rollNo.trim(), password.trim());
        if (!student.isPresent()) {
            model.addAttribute("error", "Invalid roll number or password.");
            return "login";
        }

        Student s = student.get();
        session.setAttribute("studentId", s.getId());
        session.setAttribute("studentName", s.getName());
        session.setAttribute("rollNo", s.getRollNo());
        return "redirect:/student-dashboard";
    }

    @GetMapping("/student-dashboard")
    public String studentDashboard(HttpSession session, Model model) {
        if (session.getAttribute("studentId") == null) {
            return "redirect:/login";
        }
        model.addAttribute("studentName", session.getAttribute("studentName"));
        return "student-dashboard";
    }

    @PostMapping("/join-test")
    public String joinTest(@RequestParam String testCode, HttpSession session, Model model) {
        if (session.getAttribute("studentId") == null) {
            return "redirect:/login";
        }

        Optional<Test> test = examService.getTestByCode(testCode.trim());
        if (!test.isPresent()) {
            model.addAttribute("error", "Invalid test code. Please try again.");
            model.addAttribute("studentName", session.getAttribute("studentName"));
            return "student-dashboard";
        }

        Test t = test.get();
        if (!t.getIsActive()) {
            model.addAttribute("error", "This test is no longer active.");
            model.addAttribute("studentName", session.getAttribute("studentName"));
            return "student-dashboard";
        }

        session.setAttribute("testId", t.getId());
        return "redirect:/exam";
    }

    @GetMapping("/exam")
    public String examPage(HttpSession session, Model model) {
        if (session.getAttribute("studentId") == null || session.getAttribute("testId") == null) {
            return "redirect:/login";
        }

        Long testId = (Long) session.getAttribute("testId");
        List<Question> questions = examService.getTestQuestions(testId);

        if (questions.isEmpty()) {
            model.addAttribute("error", "No questions available for this test.");
            return "exam";
        }

        model.addAttribute("questions", questions);
        model.addAttribute("studentName", session.getAttribute("studentName"));
        model.addAttribute("testId", testId);
        return "exam";
    }

    @PostMapping("/submit")
    public String submitExam(@RequestParam Map<String, String> answers,
                             HttpSession session,
                             Model model) {
        if (session.getAttribute("studentId") == null || session.getAttribute("testId") == null) {
            return "redirect:/login";
        }

        Long studentId = (Long) session.getAttribute("studentId");
        Long testId = (Long) session.getAttribute("testId");

        // Save student answers
        examService.saveStudentAnswers(studentId, testId, answers);

        // Evaluate test
        ExamService.ResultSummary result = examService.evaluateTest(studentId, testId);

        model.addAttribute("result", result);
        model.addAttribute("studentName", session.getAttribute("studentName"));
        model.addAttribute("rollNo", session.getAttribute("rollNo"));
        session.removeAttribute("testId");
        return "result";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
