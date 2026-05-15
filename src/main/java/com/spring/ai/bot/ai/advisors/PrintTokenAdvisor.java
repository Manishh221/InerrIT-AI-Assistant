package com.spring.ai.bot.ai.advisors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.LastMaxTokenSizeContentPurger;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import reactor.core.publisher.Flux;

public class PrintTokenAdvisor implements CallAdvisor, StreamAdvisor {

private Logger logger = LoggerFactory.getLogger(PrintTokenAdvisor.class);

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {

        this.logger.info("My Print advisor called");
        this.logger.info(chatClientRequest.prompt()
                .getUserMessage()
                .getText());

     ChatClientResponse chatClientResponse =   callAdvisorChain.nextCall(chatClientRequest);

        this.logger.info("response Recieved from the Model: ");
        this.logger.info("resoponse " + chatClientResponse.chatResponse().getResults().getFirst().getOutput().getText());
        this.logger.info("total token consumed: " + chatClientResponse.chatResponse().getMetadata().getUsage().getTotalTokens());

        return chatClientResponse;
    }

    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest, StreamAdvisorChain streamAdvisorChain) {
        return null;
    }

    @Override
    public String getName() {
        return "myNewAdvisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
