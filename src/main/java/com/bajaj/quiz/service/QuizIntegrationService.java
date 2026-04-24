package com.bajaj.quiz.service;

import com.bajaj.quiz.dto.Event;
import com.bajaj.quiz.dto.LeaderboardEntry;
import com.bajaj.quiz.dto.QuizPollResponse;
import com.bajaj.quiz.dto.SubmitRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class QuizIntegrationService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
    
    
    private final String REG_NO = "RA2311026010260"; 

    public void executeQuizWorkflow() {
        Set<String> processedEvents = new HashSet<>();
        Map<String, Integer> participantScores = new HashMap<>();

        System.out.println("Starting polling process...");

    
        for (int pollIndex = 0; pollIndex < 10; pollIndex++) {
            try {
                String url = BASE_URL + "/quiz/messages?regNo=" + REG_NO + "&poll=" + pollIndex;
                QuizPollResponse response = restTemplate.getForObject(url, QuizPollResponse.class);

                if (response != null && response.getEvents() != null) {
                    for (Event event : response.getEvents()) {
                        
                        String uniqueKey = event.getRoundId() + "_" + event.getParticipant();

                        if (!processedEvents.contains(uniqueKey)) {
                            processedEvents.add(uniqueKey);
                            
                            
                            participantScores.put(
                                event.getParticipant(), 
                                participantScores.getOrDefault(event.getParticipant(), 0) + event.getScore()
                            );
                        }
                    }
                }

                System.out.println("Successfully processed poll " + pollIndex);


                if (pollIndex < 9) {
                    Thread.sleep(5000); 
                }

            } catch (Exception e) {
                System.err.println("Error during poll " + pollIndex + ": " + e.getMessage());
            }
        }

        System.out.println("Polling complete. Generating leaderboard...");
        submitFinalLeaderboard(participantScores);
    }

    private void submitFinalLeaderboard(Map<String, Integer> participantScores) {
        List<LeaderboardEntry> leaderboard = participantScores.entrySet().stream()
                .map(entry -> new LeaderboardEntry(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingInt(LeaderboardEntry::getTotalScore).reversed())
                .collect(Collectors.toList());

        SubmitRequest submitRequest = new SubmitRequest(REG_NO, leaderboard);

        try {
            String submitUrl = BASE_URL + "/quiz/submit";
            String response = restTemplate.postForObject(submitUrl, submitRequest, String.class);
            System.out.println("Submission successful! Response: " + response);
        } catch (Exception e) {
            System.err.println("Failed to submit leaderboard: " + e.getMessage());
        }
    }
}