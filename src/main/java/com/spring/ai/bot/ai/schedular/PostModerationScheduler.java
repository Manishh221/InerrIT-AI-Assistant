package com.spring.ai.bot.ai.schedular;

import com.spring.ai.bot.ai.entity.PostDto;
import com.spring.ai.bot.ai.service.impl.ChatServiceImpl;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Component
@RequiredArgsConstructor
@Slf4j
public class PostModerationScheduler {

    private final RestTemplate restTemplate;
    private final ChatServiceImpl chatService;
    private final TaskScheduler taskScheduler;

    @Value("${innerit.base.url}")
    private String BASE_URL;
    @Value("${auth.token}")
    private String token;

    public void moderatePosts() {
        log.info("Running moderation from AI service...");

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", token);

            HttpEntity<Void> request = new HttpEntity<>(headers);
            ResponseEntity<PostDto[]> response =
                    restTemplate.exchange(
                            BASE_URL + "/recent?minutes=5",
                            HttpMethod.GET,
                            request,
                            PostDto[].class
                    );

            PostDto[] posts = response.getBody();

            if (posts == null) return;

            for (PostDto post : posts) {

                boolean toxic = chatService.isToxic(post.getContent());
                if (toxic) {
                    log.warn("Toxic post found: {}", post.getId());
                    deletePost(post.getId());
                }
            }
        } catch (Exception e) {
            log.error("Error in scheduler", e);
        }
    }

    private void deletePost(Long postId) {

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            restTemplate.exchange(
                    BASE_URL + "/" + postId,
                    HttpMethod.DELETE,
                    request,
                    String.class
            );
            log.info("Deleted post {}", postId);
        } catch (Exception e) {
            log.error("Delete failed {}", postId, e);
        }
    }

    @PostConstruct
    public void startModeration() {
        taskScheduler.scheduleWithFixedDelay(
                this::moderatePosts,
                Duration.ofMinutes(1));
    }
}