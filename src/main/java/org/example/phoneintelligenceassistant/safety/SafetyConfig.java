package org.example.phoneintelligenceassistant.safety;

import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.injector.DefaultContentInjector;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.tool.ToolArgumentsErrorHandler;
import dev.langchain4j.service.tool.ToolExecutionErrorHandler;
import org.example.phoneintelligenceassistant.service.ReviewSearchService;
import org.example.phoneintelligenceassistant.service.ReviewTools;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Chapter 59. */
@Configuration
public class SafetyConfig {

    @Bean
    SafeReviewAnalyst safeReviewAnalyst(ChatModel chatModel, ChatMemoryProvider chatMemoryProvider,
                                        ReviewTools reviewTools, ReviewSearchService searchService) {
        return build(chatModel, chatMemoryProvider, reviewTools,
                query -> searchService.searchReviews(query.text()).stream().map(Content::from).toList());
    }

    /**
     * The retriever and the augmentor are not beans on purpose.
     * If they were, every @AiService in the app would get them too.
     */
    public static SafeReviewAnalyst build(ChatModel chatModel, ChatMemoryProvider chatMemoryProvider,
                                          ReviewTools reviewTools, ContentRetriever retriever) {

        RetrievalAugmentor augmentor = DefaultRetrievalAugmentor.builder()
                .contentRetriever(retriever)
                .contentInjector(DefaultContentInjector.builder()
                        .promptTemplate(PromptTemplate.from(
                                "<reviews>{{contents}}</reviews> {{userMessage}}"))
                        .build())
                .build();

        return AiServices.builder(SafeReviewAnalyst.class)
                .chatModel(chatModel)
                .chatMemoryProvider(chatMemoryProvider)
                .tools(reviewTools)
                .toolArgumentsErrorHandler(ToolArgumentsErrorHandler.sendExceptionMessageToLlm())
                .toolExecutionErrorHandler(ToolExecutionErrorHandler.failInvocationUnlessVisibleToLlm())
                .retrievalAugmentor(augmentor)
                // Keep only the question in the memory, and not the ten old reviews.
                .storeRetrievedContentInChatMemory(false)
                .build();
    }

}
