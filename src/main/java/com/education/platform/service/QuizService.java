package com.education.platform.service;

import com.education.platform.entity.AnswerOption;
import com.education.platform.entity.Question;
import com.education.platform.entity.Quiz;
import com.education.platform.entity.QuizSubmission;
import com.education.platform.entity.User;
import com.education.platform.entity.Module;
import com.education.platform.repository.AnswerOptionRepository;
import com.education.platform.repository.ModuleRepository;
import com.education.platform.repository.QuestionRepository;
import com.education.platform.repository.QuizRepository;
import com.education.platform.repository.QuizSubmissionRepository;
import com.education.platform.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QuizService {
    
    private final QuizRepository quizRepository;
    private final ModuleRepository moduleRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final QuizSubmissionRepository quizSubmissionRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public Quiz createQuiz(Long moduleId, String title, String description, Integer timeLimit) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new IllegalArgumentException("Module not found with id: " + moduleId));
        
        if (quizRepository.findByModuleId(moduleId).isPresent()) {
            throw new IllegalArgumentException("Module already has a quiz");
        }
        
        Quiz quiz = new Quiz();
        quiz.setModule(module);
        quiz.setTitle(title);
        quiz.setDescription(description);
        quiz.setTimeLimit(timeLimit);
        
        return quizRepository.save(quiz);
    }
    
    @Transactional
    public Question addQuestion(Long quizId, String text, Question.QuestionType type) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found with id: " + quizId));
        
        Question question = new Question();
        question.setQuiz(quiz);
        question.setText(text);
        question.setType(type);
        
        return questionRepository.save(question);
    }
    
    @Transactional
    public AnswerOption addAnswerOption(Long questionId, String text, Boolean isCorrect) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Question not found with id: " + questionId));
        
        AnswerOption option = new AnswerOption();
        option.setQuestion(question);
        option.setText(text);
        option.setIsCorrect(isCorrect);
        
        return answerOptionRepository.save(option);
    }
    
    @Transactional
    public Quiz getQuizWithQuestions(Long id) {
        Quiz quiz = quizRepository.findByIdWithQuestions(id);
        if (quiz == null) {
            return null;
        }
        
        // Загружаем варианты ответов для всех вопросов отдельным запросом
        // Это решает проблему MultipleBagFetchException
        List<Question> questionsWithOptions = questionRepository.findByQuizIdWithOptions(id);
        
        // Обновляем список вопросов в тесте, чтобы варианты ответов были загружены
        quiz.setQuestions(questionsWithOptions);
        
        return quiz;
    }
    
    public List<Question> getQuestionsByQuiz(Long quizId) {
        return questionRepository.findByQuizId(quizId);
    }
    
    public List<AnswerOption> getAnswerOptionsByQuestion(Long questionId) {
        return answerOptionRepository.findByQuestionId(questionId);
    }
    
    @Transactional
    public QuizSubmission takeQuiz(Long quizId, Long studentId, Map<Long, List<Long>> answers) {
        // Используем метод, который правильно загружает вопросы с вариантами ответов
        Quiz quiz = getQuizWithQuestions(quizId);
        if (quiz == null) {
            throw new IllegalArgumentException("Quiz not found with id: " + quizId);
        }
        
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with id: " + studentId));
        
        // Calculate score
        int totalQuestions = quiz.getQuestions().size();
        int correctAnswers = 0;
        
        for (Question question : quiz.getQuestions()) {
            List<Long> selectedOptions = answers.get(question.getId());
            if (selectedOptions != null && !selectedOptions.isEmpty()) {
                List<AnswerOption> correctOptions = question.getOptions().stream()
                        .filter(AnswerOption::getIsCorrect)
                        .toList();
                
                List<Long> correctOptionIds = correctOptions.stream()
                        .map(AnswerOption::getId)
                        .toList();
                
                if (question.getType() == Question.QuestionType.SINGLE_CHOICE) {
                    if (selectedOptions.size() == 1 && correctOptionIds.contains(selectedOptions.get(0))) {
                        correctAnswers++;
                    }
                } else { // MULTIPLE_CHOICE
                    // Для множественного выбора проверяем равенство множеств
                    java.util.Set<Long> selectedSet = new java.util.HashSet<>(selectedOptions);
                    java.util.Set<Long> correctSet = new java.util.HashSet<>(correctOptionIds);
                    if (selectedSet.equals(correctSet)) {
                        correctAnswers++;
                    }
                }
            }
        }
        
        int score = totalQuestions > 0 ? (correctAnswers * 100) / totalQuestions : 0;
        
        QuizSubmission submission = new QuizSubmission();
        submission.setQuiz(quiz);
        submission.setStudent(student);
        submission.setScore(score);
        submission.setTakenAt(LocalDateTime.now());
        
        return quizSubmissionRepository.save(submission);
    }
    
    public List<QuizSubmission> getQuizSubmissionsByStudent(Long studentId) {
        return quizSubmissionRepository.findByStudentId(studentId);
    }
    
    public List<QuizSubmission> getQuizSubmissionsByQuiz(Long quizId) {
        return quizSubmissionRepository.findByQuizId(quizId);
    }
}

