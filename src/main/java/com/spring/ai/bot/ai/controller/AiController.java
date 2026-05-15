package com.spring.ai.bot.ai.controller;

import com.spring.ai.bot.ai.entity.Response;
import com.spring.ai.bot.ai.service.ChatService;
import com.spring.ai.bot.ai.service.impl.ChatServiceImpl;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins="*")
@RequiredArgsConstructor
public class AiController {

    private final ChatService chatService;

    @GetMapping(value = "/chat")
    public ResponseEntity<String> chat(@RequestParam(value = "q", required = true) String msg,
                                       @RequestHeader("userId") String userId,
                                       @RequestHeader("Authorization") String authHeader
    ) {
        return ResponseEntity.ok(chatService.chatResponse(msg, userId, authHeader));
    }

    @PostMapping(value = "/load-data")
    public ResponseEntity<String> chat(@RequestBody Map<String, List<String>> body,  @RequestHeader("userId") String userId) {
        List<String> data = body.get("data");
        return ResponseEntity.ok(chatService.loadDataIntoVectorDb(data ));
    }
}
