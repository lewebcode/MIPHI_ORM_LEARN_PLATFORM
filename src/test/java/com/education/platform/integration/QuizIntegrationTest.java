package com.education.platform.integration;

import com.education.platform.entity.*;
import com.education.platform.repository.*;
import com.education.platform.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class QuizIntegrationTest {
    
    @Autowired
    private QuizService quizService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private CategoryService categoryService;
    
    @Autowired
    private ModuleService moduleService;
    
    @Autowired
    private QuestionRepository questionRepository;
    
    @Autowired
    private AnswerOptionRepository answerOptionRepository;
    
    @Autowired
    private QuizSubmissionRepository quizSubmissionRepository;
    
    private User student;
    private Category category;
    private Course course;
    private com.education.platform.entity.Module module;
    private Quiz quiz;
    private Question question1;
    private Question question2;
    
    @BeforeEach
    void setUp() {
        User teacher = userService.createUser("Teacher", "teacher@example.com", User.UserRole.TEACHER);
        student = userService.createUser("Student", "student@example.com", User.UserRole.STUDENT);
        category = categoryService.createCategory("Test Category", "Test Description");
        course = courseService.createCourse(
                "Test Course",
                "Test Description",
                category.getId(),
                teacher.getId()
        );
        module = moduleService.createModule(
                course.getId(),
                "Test Module",
                "Test Module Description",
                1
        );
        quiz = quizService.createQuiz(
                module.getId(),
                "Test Quiz",
                "Quiz Description",
                30
        );
        
        question1 = quizService.addQuestion(
                quiz.getId(),
                "What is 2+2?",
                Question.QuestionType.SINGLE_CHOICE
        );
        
        question2 = quizService.addQuestion(
                quiz.getId(),
                "Select all programming languages",
                Question.QuestionType.MULTIPLE_CHOICE
        );
        
        // Add answer options for question1
        AnswerOption correct1 = quizService.addAnswerOption(question1.getId(), "4", true);
        quizService.addAnswerOption(question1.getId(), "3", false);
        quizService.addAnswerOption(question1.getId(), "5", false);
        
        // Add answer options for question2
        AnswerOption correct2a = quizService.addAnswerOption(question2.getId(), "Java", true);
        AnswerOption correct2b = quizService.addAnswerOption(question2.getId(), "Python", true);
        quizService.addAnswerOption(question2.getId(), "HTML", false);
    }
    
    @Test
    void testCreateQuiz() {
        assertNotNull(quiz.getId());
        assertEquals("Test Quiz", quiz.getTitle());
        assertEquals(module.getId(), quiz.getModule().getId());
    }
    
    @Test
    void testAddQuestions() {
        List<Question> questions = quizService.getQuestionsByQuiz(quiz.getId());
        assertEquals(2, questions.size());
    }
    
    @Test
    void testAddAnswerOptions() {
        List<AnswerOption> options1 = quizService.getAnswerOptionsByQuestion(question1.getId());
        assertEquals(3, options1.size());
        
        List<AnswerOption> options2 = quizService.getAnswerOptionsByQuestion(question2.getId());
        assertEquals(3, options2.size());
    }
    
    @Test
    void testTakeQuiz() {
        Quiz quizWithQuestions = quizService.getQuizWithQuestions(quiz.getId());
        
        // Get correct answer IDs
        List<AnswerOption> correctOptions1 = quizWithQuestions.getQuestions().get(0).getOptions().stream()
                .filter(AnswerOption::getIsCorrect)
                .toList();
        Long correctAnswer1 = correctOptions1.get(0).getId();
        
        List<AnswerOption> correctOptions2 = quizWithQuestions.getQuestions().get(1).getOptions().stream()
                .filter(AnswerOption::getIsCorrect)
                .toList();
        List<Long> correctAnswers2 = correctOptions2.stream()
                .map(AnswerOption::getId)
                .toList();
        
        Map<Long, List<Long>> answers = new HashMap<>();
        answers.put(question1.getId(), List.of(correctAnswer1));
        answers.put(question2.getId(), correctAnswers2);
        
        QuizSubmission submission = quizService.takeQuiz(quiz.getId(), student.getId(), answers);
        
        assertNotNull(submission.getId());
        assertEquals(100, submission.getScore()); // Both questions correct
        assertEquals(quiz.getId(), submission.getQuiz().getId());
        assertEquals(student.getId(), submission.getStudent().getId());
    }
    
    @Test
    void testTakeQuizPartialScore() {
        Quiz quizWithQuestions = quizService.getQuizWithQuestions(quiz.getId());
        
        // Get correct answer for question1
        List<AnswerOption> correctOptions1 = quizWithQuestions.getQuestions().get(0).getOptions().stream()
                .filter(AnswerOption::getIsCorrect)
                .toList();
        Long correctAnswer1 = correctOptions1.get(0).getId();
        
        // Get wrong answer for question2
        List<AnswerOption> wrongOptions2 = quizWithQuestions.getQuestions().get(1).getOptions().stream()
                .filter(opt -> !opt.getIsCorrect())
                .toList();
        Long wrongAnswer2 = wrongOptions2.get(0).getId();
        
        Map<Long, List<Long>> answers = new HashMap<>();
        answers.put(question1.getId(), List.of(correctAnswer1));
        answers.put(question2.getId(), List.of(wrongAnswer2));
        
        QuizSubmission submission = quizService.takeQuiz(quiz.getId(), student.getId(), answers);
        
        assertEquals(50, submission.getScore()); // Only one question correct
    }
    
    @Test
    void testGetQuizSubmissions() {
        Quiz quizWithQuestions = quizService.getQuizWithQuestions(quiz.getId());
        List<AnswerOption> correctOptions1 = quizWithQuestions.getQuestions().get(0).getOptions().stream()
                .filter(AnswerOption::getIsCorrect)
                .toList();
        List<AnswerOption> correctOptions2 = quizWithQuestions.getQuestions().get(1).getOptions().stream()
                .filter(AnswerOption::getIsCorrect)
                .toList();
        
        Map<Long, List<Long>> answers = new HashMap<>();
        answers.put(question1.getId(), List.of(correctOptions1.get(0).getId()));
        answers.put(question2.getId(), correctOptions2.stream().map(AnswerOption::getId).toList());
        
        quizService.takeQuiz(quiz.getId(), student.getId(), answers);
        
        List<QuizSubmission> submissions = quizService.getQuizSubmissionsByQuiz(quiz.getId());
        assertEquals(1, submissions.size());
    }
}




