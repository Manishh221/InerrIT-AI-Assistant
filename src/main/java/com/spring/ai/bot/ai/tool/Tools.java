package com.spring.ai.bot.ai.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class Tools {

    private final String token;
    private final RestTemplate restTemplate = new RestTemplate();

    record PostInput(String title, String content, String category) {
    }

    public Tools(String token) {
        this.token = token;
    }

    @Tool(description = "Create a social media post. Requires a title and content.")
    public String createPost(PostInput input) {
        log.info("Tool called with input: {}", input);

        if (input.title() == null || input.content() == null) {
            return "Invalid input: title and content are required.";
        }

        Map<String, Object> body = new HashMap<>();
        body.put("title", input.title());
        body.put("content", input.content());
        body.put("category", input.category);
        body.put("anonymous", false);
        body.put("location", "India");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization",
                token.startsWith("Bearer ") ? token : "Bearer " + token);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            restTemplate.postForObject(
                    "http://localhost:8080/api/posts",
                    request,
                    String.class
            );
            return " Post created: " + input.title();
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            return "Failed to create post: " + e.getStatusCode();
        }
    }

    @Tool(description = "Delete all posts")
    public String deleteAllPosts() {
        log.info("Tool called: deleteAllPosts");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization",
                token.startsWith("Bearer ") ? token : "Bearer " + token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            restTemplate.exchange(
                    "http://localhost:8080/api/posts/deleteAllPosts",
                    HttpMethod.DELETE,
                    request,
                    String.class
            );
            return "All posts deleted successfully.";

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            return "Failed to delete posts: " + e.getStatusCode();
        }
    }
}