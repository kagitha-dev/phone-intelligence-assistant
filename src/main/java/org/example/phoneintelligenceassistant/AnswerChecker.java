package org.example.phoneintelligenceassistant;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import org.example.phoneintelligenceassistant.model.Verdict;

import java.util.List;

import static dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT;

/**
 * Chapter 57. A model that checks another model's answer.
 * EXPLICIT: no memory and no tools, so one check never changes the next one.
 */
@AiService(wiringMode = EXPLICIT, chatModel = "ollamaChatModel")
public interface AnswerChecker {

    @SystemMessage("""
            You compare an answer with customer reviews.
            Don't answer the question yourself.
            reason: one short line about what the reviews say.
            supported: true if the answer agrees with the reviews,
            false if it says something that the reviews don't.
            """)
    @UserMessage("""
            Reviews: {{reviews}}
            Question: {{question}}
            Answer: {{answer}}
            """)
    Verdict check(@V("reviews") List<String> reviews,
                  @V("question") String question, @V("answer") String answer);

}
