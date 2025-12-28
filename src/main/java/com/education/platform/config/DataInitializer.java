package com.education.platform.config;

import com.education.platform.entity.Course;
import com.education.platform.entity.Category;
import com.education.platform.entity.User;
import com.education.platform.entity.Module;
import com.education.platform.entity.Lesson;
import com.education.platform.entity.Assignment;
import com.education.platform.entity.Question;
import com.education.platform.entity.Quiz;
import com.education.platform.service.UserService;
import com.education.platform.service.CategoryService;
import com.education.platform.service.CourseService;
import com.education.platform.service.ModuleService;
import com.education.platform.service.LessonService;
import com.education.platform.service.AssignmentService;
import com.education.platform.service.EnrollmentService;
import com.education.platform.service.QuizService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Profile("!test")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final UserService userService;
    private final CategoryService categoryService;
    private final CourseService courseService;
    private final ModuleService moduleService;
    private final LessonService lessonService;
    private final AssignmentService assignmentService;
    private final EnrollmentService enrollmentService;
    private final QuizService quizService;
    
    @Override
    public void run(String... args) {
        log.info("Initializing demo data...");
        
        try {
            // Create users
            User teacher1 = userService.createUser(
                    "Иван Преподаватель",
                    "teacher1@example.com",
                    User.UserRole.TEACHER
            );
            
            User teacher2 = userService.createUser(
                    "Мария Преподаватель",
                    "teacher2@example.com",
                    User.UserRole.TEACHER
            );
            
            User student1 = userService.createUser(
                    "Петр Студент",
                    "student1@example.com",
                    User.UserRole.STUDENT
            );
            
            User student2 = userService.createUser(
                    "Анна Студент",
                    "student2@example.com",
                    User.UserRole.STUDENT
            );
            
            // Create categories
            Category programming = categoryService.createCategory(
                    "Программирование",
                    "Курсы по программированию"
            );
            
            Category design = categoryService.createCategory(
                    "Дизайн",
                    "Курсы по дизайну"
            );
            
            // Create courses
            Course javaCourse = courseService.createCourse(
                    "Основы Java",
                    "Введение в программирование на Java. Изучите основы языка, ООП и работу с коллекциями.",
                    programming.getId(),
                    teacher1.getId()
            );
            
            Course springCourse = courseService.createCourse(
                    "Spring Boot для начинающих",
                    "Изучите создание веб-приложений с использованием Spring Boot и Hibernate.",
                    programming.getId(),
                    teacher1.getId()
            );
            
            Course designCourse = courseService.createCourse(
                    "Основы веб-дизайна",
                    "Изучите принципы создания красивых и функциональных веб-интерфейсов.",
                    design.getId(),
                    teacher2.getId()
            );
            
            // Create modules for Java course
            Module module1 = moduleService.createModule(
                    javaCourse.getId(),
                    "Модуль 1: Введение в Java",
                    "Основы языка Java",
                    1
            );
            
            Module module2 = moduleService.createModule(
                    javaCourse.getId(),
                    "Модуль 2: Объектно-ориентированное программирование",
                    "Классы, объекты, наследование",
                    2
            );
            
            // Create lessons
            Lesson lesson1 = lessonService.createLesson(
                    module1.getId(),
                    "Урок 1: Первая программа",
                    "Создайте свою первую программу на Java",
                    "https://example.com/video1",
                    1
            );
            
            Lesson lesson2 = lessonService.createLesson(
                    module1.getId(),
                    "Урок 2: Переменные и типы данных",
                    "Изучите основные типы данных в Java",
                    "https://example.com/video2",
                    2
            );
            
            Lesson lesson3 = lessonService.createLesson(
                    module2.getId(),
                    "Урок 1: Классы и объекты",
                    "Создание классов и объектов в Java",
                    "https://example.com/video3",
                    1
            );
            
            // Create assignments
            Assignment assignment1 = assignmentService.createAssignment(
                    lesson1.getId(),
                    "Домашнее задание 1",
                    "Создайте программу Hello World",
                    LocalDateTime.now().plusDays(7),
                    100
            );
            
            Assignment assignment2 = assignmentService.createAssignment(
                    lesson2.getId(),
                    "Домашнее задание 2",
                    "Работа с переменными и типами данных",
                    LocalDateTime.now().plusDays(10),
                    100
            );
            
            // Create quiz
            Quiz quiz1 = quizService.createQuiz(
                    module1.getId(),
                    "Тест по модулю 1",
                    "Проверьте свои знания основ Java",
                    30
            );
            
            Question question1 = quizService.addQuestion(
                    quiz1.getId(),
                    "Что такое JVM?",
                    Question.QuestionType.SINGLE_CHOICE
            );
            
            quizService.addAnswerOption(question1.getId(), "Java Virtual Machine", true);
            quizService.addAnswerOption(question1.getId(), "Java Variable Manager", false);
            quizService.addAnswerOption(question1.getId(), "Java Version Manager", false);
            
            Question question2 = quizService.addQuestion(
                    quiz1.getId(),
                    "Какие из следующих типов являются примитивными?",
                    Question.QuestionType.MULTIPLE_CHOICE
            );
            
            quizService.addAnswerOption(question2.getId(), "int", true);
            quizService.addAnswerOption(question2.getId(), "String", false);
            quizService.addAnswerOption(question2.getId(), "boolean", true);
            quizService.addAnswerOption(question2.getId(), "double", true);
            
            // Enroll students
            enrollmentService.enrollStudent(javaCourse.getId(), student1.getId());
            enrollmentService.enrollStudent(javaCourse.getId(), student2.getId());
            enrollmentService.enrollStudent(springCourse.getId(), student1.getId());
            
            log.info("Demo data initialized successfully!");
            log.info("Created: {} users, {} categories, {} courses, {} modules, {} lessons, {} assignments, {} quizzes",
                    userService.getAllUsers().size(),
                    categoryService.getAllCategories().size(),
                    courseService.getAllCourses().size(),
                    moduleService.getModulesByCourse(javaCourse.getId()).size(),
                    lessonService.getLessonsByModule(module1.getId()).size() + lessonService.getLessonsByModule(module2.getId()).size(),
                    2,
                    1);
        } catch (Exception e) {
            log.error("Error initializing demo data", e);
        }
    }
}

