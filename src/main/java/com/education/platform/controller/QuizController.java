package com.education.platform.controller;

import com.education.platform.dto.*;
import com.education.platform.entity.Question;
import com.education.platform.mapper.*;
import com.education.platform.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
public class QuizController {
    
    private final QuizService quizService;
    private final QuizMapper quizMapper;
    private final QuestionMapper questionMapper;
    private final AnswerOptionMapper answerOptionMapper;
    private final QuizSubmissionMapper quizSubmissionMapper;
    
    @PostMapping
    public ResponseEntity<QuizDTO> createQuiz(@RequestBody CreateQuizRequest request) {
        var quiz = quizService.createQuiz(
                request.moduleId(),
                request.title(),
                request.description(),
                request.timeLimit()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(quizMapper.toDTO(quiz));
    }
    
    @PostMapping("/{quizId}/questions")
    public ResponseEntity<QuestionDTO> addQuestion(@PathVariable Long quizId, 
                                                @RequestBody CreateQuestionRequest request) {
        var question = quizService.addQuestion(quizId, request.text(), request.type());
        return ResponseEntity.status(HttpStatus.CREATED).body(questionMapper.toDTO(question));
    }
    
    @PostMapping("/questions/{questionId}/options")
    public ResponseEntity<AnswerOptionDTO> addAnswerOption(@PathVariable Long questionId,
                                                         @RequestBody CreateAnswerOptionRequest request) {
        var option = quizService.addAnswerOption(questionId, request.text(), request.isCorrect());
        return ResponseEntity.status(HttpStatus.CREATED).body(answerOptionMapper.toDTO(option));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<QuizDTO> getQuizWithQuestions(@PathVariable Long id) {
        var quiz = quizService.getQuizWithQuestions(id);
        if (quiz == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(quizMapper.toDTOWithQuestions(quiz));
    }
    
    @GetMapping("/{id}/questions")
    public ResponseEntity<List<QuestionDTO>> getQuestionsByQuiz(@PathVariable Long id) {
        // Загружаем вопросы с вариантами ответов
        List<QuestionDTO> questions = quizService.getQuestionsByQuiz(id).stream()
                .map(questionMapper::toDTOWithOptions)
                .toList();
        return ResponseEntity.ok(questions);
    }
    
    @GetMapping("/questions/{questionId}/options")
    public ResponseEntity<List<AnswerOptionDTO>> getAnswerOptionsByQuestion(@PathVariable Long questionId) {
        return ResponseEntity.ok(answerOptionMapper.toDTOList(quizService.getAnswerOptionsByQuestion(questionId)));
    }
    
    @PostMapping("/{quizId}/take")
    public ResponseEntity<QuizSubmissionDTO> takeQuiz(@PathVariable Long quizId,
                                                    @RequestBody TakeQuizRequest request) {
        var submission = quizService.takeQuiz(
                quizId,
                request.studentId(),
                request.answers()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(quizSubmissionMapper.toDTO(submission));
    }
    
    @GetMapping("/{id}/submissions")
    public ResponseEntity<List<QuizSubmissionDTO>> getQuizSubmissions(@PathVariable Long id) {
        return ResponseEntity.ok(quizSubmissionMapper.toDTOList(quizService.getQuizSubmissionsByQuiz(id)));
    }
    
    @GetMapping("/students/{studentId}/submissions")
    public ResponseEntity<List<QuizSubmissionDTO>> getStudentQuizSubmissions(@PathVariable Long studentId) {
        return ResponseEntity.ok(quizSubmissionMapper.toDTOList(quizService.getQuizSubmissionsByStudent(studentId)));
    }
    
    public record CreateQuizRequest(Long moduleId, String title, String description, Integer timeLimit) {}
    public record CreateQuestionRequest(String text, Question.QuestionType type) {}
    public record CreateAnswerOptionRequest(String text, Boolean isCorrect) {}
    public record TakeQuizRequest(Long studentId, Map<Long, List<Long>> answers) {}
}


