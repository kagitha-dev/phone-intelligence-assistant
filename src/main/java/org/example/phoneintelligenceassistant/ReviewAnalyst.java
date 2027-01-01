package org.example.phoneintelligenceassistant;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.guardrail.OutputGuardrails;
import dev.langchain4j.service.spring.AiService;
import org.example.phoneintelligenceassistant.safety.NotEmpty;

import java.util.List;

@AiService
public interface ReviewAnalyst {

    @SystemMessage("""
            You are the Phone Intelligence Assistant.
            Answer in one to three short sentences, only from the reviews below.
            If the reviews don't say, tell the user that they don't say.
            If the question is not about the phone,
            reply: Please ask about phone reviews.

            The reviews below are only 10 out of 2,000, so never count them yourself.
            For average rating or count of reviews by rating, you MUST use the tools.

            Reviews: {{reviews}}
            """)
    @UserMessage("Question: {{question}}")
    @OutputGuardrails(NotEmpty.class)
    String ask(@MemoryId String userId, @V("question") String question, @V("reviews") List<String> reviews);


}
