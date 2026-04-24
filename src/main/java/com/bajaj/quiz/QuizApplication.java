package com.bajaj.quiz;

import com.bajaj.quiz.service.QuizIntegrationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class QuizApplication {

	public static void main(String[] args) {
		SpringApplication.run(QuizApplication.class, args);
	}

	@Bean
	public CommandLineRunner run(QuizIntegrationService quizService) {
		return args -> {
			System.out.println("====== Quiz Leaderboard System Initialized ======");
			quizService.executeQuizWorkflow();
		};
	}
}