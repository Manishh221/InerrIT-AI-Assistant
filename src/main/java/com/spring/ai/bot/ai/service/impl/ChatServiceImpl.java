package com.spring.ai.bot.ai.service.impl;

import com.spring.ai.bot.ai.service.ChatService;
import com.spring.ai.bot.ai.tool.Tools;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatClient chatClient;

    @Value("classpath:/promts/user_msg.st")
    private Resource userMsg;

    @Value("classpath:/promts/system_msg.st")
    private Resource systemMsg;

    private final VectorStore vectorStore;

    public String loadDataIntoVectorDb(List<String> messages) {

        List<Document> documents = messages.stream()
                .map(msg -> new Document(msg))
                .toList();
        vectorStore.add(documents);
        return "Data stored successfully";
    }

    @Override
        public String chatResponse(String query, String userId, String token) {

        String context = vectorDoc(query);

        String response = chatClient
                .prompt()
                .system(systemMsg)
                .tools(new Tools(token))
                .user(u -> u.text("""
                                    Context:
                                    %s
                                    
                                    Question:
                                    %s
""".formatted(context, query)))
                .advisors(u -> {
                    u.param(ChatMemory.CONVERSATION_ID, userId);
                })
                .call()
                .content();
        return response;
    }

    public String vectorDoc(String query){

        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .similarityThreshold(0.8)
                .topK(10)
                .build();

        // Retrieve documents similar to a query
        List<Document> results = this.vectorStore.similaritySearch(searchRequest);

        if (results.isEmpty()) {
            return "";
        }

        String context = results.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n"));

        return context;
    }

    public boolean isToxic(String content) {
        String prompt = """
        You are a strict content moderation system.
        Classify the following text as TOXIC or CLEAN.
        Reply with ONLY one word: TOXIC or CLEAN.

        Text: %s
        """.formatted(content);

        String response = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        if (response == null) return false;

        return response.trim().equalsIgnoreCase("TOXIC");
    }


}
