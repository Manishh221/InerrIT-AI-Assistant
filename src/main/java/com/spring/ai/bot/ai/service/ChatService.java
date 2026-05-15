package com.spring.ai.bot.ai.service;

import com.spring.ai.bot.ai.entity.Response;
import reactor.core.publisher.Flux;

import java.util.List;

public interface ChatService {

    public String chatResponse(String query, String userId, String token);

    public String loadDataIntoVectorDb(List<String> messages);


}
