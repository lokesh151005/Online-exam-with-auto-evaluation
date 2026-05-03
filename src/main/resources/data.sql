-- Sample Teacher Data
INSERT INTO teachers (email, name, password, created_at)
VALUES ('teacher@example.com', 'John Smith', 'password123', CURRENT_TIMESTAMP);

-- Sample Test Data
INSERT INTO tests (test_code, test_name, description, teacher_id, total_questions, created_at, start_time, end_time, is_active)
VALUES ('ABC12345', 'Java Programming Quiz', 'Test your knowledge on Java fundamentals', 1, 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, DATEADD(HOUR, 2, CURRENT_TIMESTAMP), TRUE);

-- Sample Questions Data (linked to the test)
INSERT INTO questions (test_id, question_text, option_a, option_b, option_c, option_d, correct_option, explanation)
VALUES (1, 'What does DBMS stand for?', 'Data Backup Management System', 'Database Management System', 'Digital Basic Management Setup', 'Data Block Mapping Service', 'B', 'DBMS means Database Management System.');

INSERT INTO questions (test_id, question_text, option_a, option_b, option_c, option_d, correct_option, explanation)
VALUES (1, 'Which language is mainly used in Spring Boot backend?', 'Java', 'Python', 'C', 'Ruby', 'A', 'Spring Boot applications are commonly built using Java.');

INSERT INTO questions (test_id, question_text, option_a, option_b, option_c, option_d, correct_option, explanation)
VALUES (1, 'Which SQL command is used to get data from a table?', 'INSERT', 'UPDATE', 'SELECT', 'DELETE', 'C', 'SELECT is used to retrieve records.');

INSERT INTO questions (test_id, question_text, option_a, option_b, option_c, option_d, correct_option, explanation)
VALUES (1, 'What is the default HTTP method for loading a page?', 'GET', 'POST', 'PUT', 'PATCH', 'A', 'Pages are typically fetched using GET requests.');

INSERT INTO questions (test_id, question_text, option_a, option_b, option_c, option_d, correct_option, explanation)
VALUES (1, 'Which annotation creates a REST/web controller in Spring MVC?', '@Service', '@Controller', '@Repository', '@Entity', 'B', '@Controller marks a Spring MVC controller.');
