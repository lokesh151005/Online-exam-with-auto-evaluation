package com.exam.online.controller;

import com.exam.online.model.Question;
import com.exam.online.model.Teacher;
import com.exam.online.model.Test;
import com.exam.online.service.TeacherService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/teacher")
public class TeacherController {

    private final TeacherService teacherService;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping("/register")
    public String registerPage() {
        return "teacher-register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String email,
                           @RequestParam String name,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           Model model) {
        if (email.trim().isEmpty() || name.trim().isEmpty() || password.trim().isEmpty()) {
            model.addAttribute("error", "All fields are required.");
            return "teacher-register";
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            return "teacher-register";
        }

        if (password.length() < 6) {
            model.addAttribute("error", "Password must be at least 6 characters.");
            return "teacher-register";
        }

        boolean registered = teacherService.registerTeacher(email.trim(), name.trim(), password);
        if (!registered) {
            model.addAttribute("error", "Email already registered. Please log in.");
            return "teacher-register";
        }

        model.addAttribute("success", "Registration successful! Please log in.");
        return "redirect:/teacher/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "teacher-login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        Optional<Teacher> teacher = teacherService.loginTeacher(email.trim(), password);
        if (!teacher.isPresent()) {
            model.addAttribute("error", "Invalid email or password.");
            return "teacher-login";
        }

        Teacher t = teacher.get();
        session.setAttribute("teacherId", t.getId());
        session.setAttribute("teacherName", t.getName());
        session.setAttribute("teacherEmail", t.getEmail());
        return "redirect:/teacher/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (session.getAttribute("teacherId") == null) {
            return "redirect:/teacher/login";
        }

        Long teacherId = (Long) session.getAttribute("teacherId");
        List<Test> tests = teacherService.getTeacherTests(teacherId);

        model.addAttribute("tests", tests);
        model.addAttribute("teacherName", session.getAttribute("teacherName"));
        return "teacher-dashboard";
    }

    @GetMapping("/create-test")
    public String createTestPage(HttpSession session, Model model) {
        if (session.getAttribute("teacherId") == null) {
            return "redirect:/teacher/login";
        }
        model.addAttribute("teacherName", session.getAttribute("teacherName"));
        return "create-test";
    }

    @PostMapping("/create-test")
    public String createTest(@RequestParam String testName,
                             @RequestParam String description,
                             @RequestParam String startTime,
                             @RequestParam String endTime,
                             HttpSession session,
                             Model model) {
        if (session.getAttribute("teacherId") == null) {
            return "redirect:/teacher/login";
        }

        Long teacherId = (Long) session.getAttribute("teacherId");

        try {
            LocalDateTime start = LocalDateTime.parse(startTime, formatter);
            LocalDateTime end = LocalDateTime.parse(endTime, formatter);

            if (end.isBefore(start) || end.isEqual(start)) {
                model.addAttribute("error", "End time must be after start time.");
                model.addAttribute("teacherName", session.getAttribute("teacherName"));
                return "create-test";
            }

            Test test = teacherService.createTest(testName, description, teacherId, start, end);
            session.setAttribute("testId", test.getId());
            return "redirect:/teacher/add-questions";
        } catch (Exception e) {
            model.addAttribute("error", "Invalid date/time format.");
            model.addAttribute("teacherName", session.getAttribute("teacherName"));
            return "create-test";
        }
    }

    @GetMapping("/add-questions")
    public String addQuestionsPage(HttpSession session, Model model) {
        if (session.getAttribute("teacherId") == null || session.getAttribute("testId") == null) {
            return "redirect:/teacher/dashboard";
        }

        Long testId = (Long) session.getAttribute("testId");
        Optional<Test> test = teacherService.getTestById(testId);

        if (!test.isPresent()) {
            return "redirect:/teacher/dashboard";
        }

        List<Question> questions = teacherService.getTestQuestions(testId);
        model.addAttribute("test", test.get());
        model.addAttribute("questions", questions);
        model.addAttribute("teacherName", session.getAttribute("teacherName"));
        return "add-questions";
    }

    @PostMapping("/add-question")
    public String addQuestion(@RequestParam String questionText,
                              @RequestParam String optionA,
                              @RequestParam String optionB,
                              @RequestParam String optionC,
                              @RequestParam String optionD,
                              @RequestParam String correctOption,
                              @RequestParam String explanation,
                              HttpSession session,
                              Model model) {
        if (session.getAttribute("testId") == null) {
            return "redirect:/teacher/dashboard";
        }

        Long testId = (Long) session.getAttribute("testId");

        if (questionText.trim().isEmpty() || optionA.trim().isEmpty() || optionB.trim().isEmpty() ||
                optionC.trim().isEmpty() || optionD.trim().isEmpty() || correctOption.isEmpty()) {
            model.addAttribute("error", "All fields are required.");
            model.addAttribute("test", teacherService.getTestById(testId).get());
            model.addAttribute("questions", teacherService.getTestQuestions(testId));
            model.addAttribute("teacherName", session.getAttribute("teacherName"));
            return "add-questions";
        }

        teacherService.addSingleQuestion(testId, questionText.trim(), optionA.trim(), optionB.trim(),
                optionC.trim(), optionD.trim(), correctOption, explanation.trim());

        model.addAttribute("success", "Question added successfully!");
        model.addAttribute("test", teacherService.getTestById(testId).get());
        model.addAttribute("questions", teacherService.getTestQuestions(testId));
        model.addAttribute("teacherName", session.getAttribute("teacherName"));
        return "add-questions";
    }

    @GetMapping("/test/{testId}/link")
    public String getTestLink(@PathVariable Long testId, HttpSession session, Model model) {
        if (session.getAttribute("teacherId") == null) {
            return "redirect:/teacher/login";
        }

        Optional<Test> test = teacherService.getTestById(testId);
        if (!test.isPresent() || !test.get().getTeacherId().equals(session.getAttribute("teacherId"))) {
            return "redirect:/teacher/dashboard";
        }

        Test t = test.get();
        String testLink = "http://localhost:8080/student-dashboard";
        model.addAttribute("test", t);
        model.addAttribute("testCode", t.getTestCode());
        model.addAttribute("testLink", testLink);
        model.addAttribute("teacherName", session.getAttribute("teacherName"));
        return "test-link";
    }

    @GetMapping("/test/{testId}/questions")
    public String viewTestQuestions(@PathVariable Long testId, HttpSession session, Model model) {
        if (session.getAttribute("teacherId") == null) {
            return "redirect:/teacher/login";
        }

        Optional<Test> test = teacherService.getTestById(testId);
        if (!test.isPresent() || !test.get().getTeacherId().equals(session.getAttribute("teacherId"))) {
            return "redirect:/teacher/dashboard";
        }

        List<Question> questions = teacherService.getTestQuestions(testId);
        model.addAttribute("test", test.get());
        model.addAttribute("questions", questions);
        model.addAttribute("teacherName", session.getAttribute("teacherName"));
        return "view-test-questions";
    }

    @PostMapping("/delete-question/{questionId}")
    public String deleteQuestion(@PathVariable Long questionId, HttpSession session, Model model) {
        if (session.getAttribute("teacherId") == null) {
            return "redirect:/teacher/login";
        }

        teacherService.deleteQuestion(questionId);
        Long testId = (Long) session.getAttribute("testId");
        return "redirect:/teacher/add-questions";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
