package org.example.phoneintelligenceassistant.configuration;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import org.example.phoneintelligenceassistant.BuyingGuide;
import org.example.phoneintelligenceassistant.service.ReviewTools;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfig {

    @Bean
    BuyingGuide buyingGuide(ChatModel chatModel, ReviewTools reviewTools) {
        return AiServices.builder(BuyingGuide.class)
                .chatModel(chatModel)
                .tools(reviewTools)
                .maxToolCallingRoundTrips(10)
                .build();
    }

}
