package com.project.examportalbackend.controllers;

import com.project.examportalbackend.models.Question;
import com.project.examportalbackend.models.Quiz;
import com.project.examportalbackend.models.QuizResult;
import com.project.examportalbackend.services.QuestionService;
import com.project.examportalbackend.services.QuizResultService;
import com.project.examportalbackend.services.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

@CrossOrigin
@RestController
@RequestMapping("/api/quizResult")
public class QuizResultController {

    @Autowired
    private QuestionService questionService;

    @Autowired
    private QuizService quizService;

    @Autowired
    private QuizResultService quizResultService;

    // ===================== SUBMIT QUIZ =====================
    @PostMapping(value = "/submit", params = {"userId", "quizId"})
    public ResponseEntity<?> submitQuiz(
            @RequestParam Long userId,
            @RequestParam Long quizId,
            @RequestBody HashMap<String, String> answers
    ) {

        Quiz quiz = quizService.getQuiz(quizId);

        int totalQuestions = quiz.getQuestions().size();
        float marksPerQuestion = 5;   // 5 marks per question
        int correctAnswers = 0;

        for (Map.Entry<String, String> entry : answers.entrySet()) {

            Long questionId = Long.valueOf(entry.getKey());
            String submittedValue = entry.getValue().trim();

            Question question = questionService.getQuestion(questionId);
            if (question == null) continue;

            String correctAnswer = question.getAnswer().trim();
            String actualSelectedAnswer = "";

            // Handle option-based answers from frontend
            switch (submittedValue) {
                case "option1":
                    actualSelectedAnswer = question.getOption1();
                    break;
                case "option2":
                    actualSelectedAnswer = question.getOption2();
                    break;
                case "option3":
                    actualSelectedAnswer = question.getOption3();
                    break;
                case "option4":
                    actualSelectedAnswer = question.getOption4();
                    break;
                default:
                    // If frontend sends actual answer text
                    actualSelectedAnswer = submittedValue;
            }

            if (actualSelectedAnswer != null &&
                    correctAnswer.equalsIgnoreCase(actualSelectedAnswer.trim())) {
                correctAnswers++;
            }
        }

        float totalObtainedMarks = correctAnswers * marksPerQuestion;

        QuizResult quizResult = new QuizResult();
        quizResult.setUserId(userId);
        quizResult.setQuiz(quiz);
        quizResult.setTotalObtainedMarks(totalObtainedMarks);

        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));
        quizResult.setAttemptDatetime(
                now.toLocalDate() + " " + now.toLocalTime().toString().substring(0, 8)
        );

        quizResultService.addQuizResult(quizResult);

        return ResponseEntity.ok(quizResult);
    }

    // ===================== USER RESULTS =====================
    @GetMapping(value = "/", params = "userId")
    public ResponseEntity<?> getQuizResultsByUser(@RequestParam Long userId) {
        List<QuizResult> results = quizResultService.getQuizResultsByUser(userId);
        Collections.reverse(results);
        return ResponseEntity.ok(results);
    }

    // ===================== ALL RESULTS (ADMIN) =====================
    @GetMapping("/all")
    public ResponseEntity<?> getAllQuizResults() {
        List<QuizResult> results = quizResultService.getQuizResults();
        Collections.reverse(results);
        return ResponseEntity.ok(results);
    }
}