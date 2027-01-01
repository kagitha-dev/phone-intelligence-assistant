package org.example.phoneintelligenceassistant;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.guardrail.OutputGuardrails;
import org.example.phoneintelligenceassistant.safety.NotEmpty;

/**
 * Chapter 50. Our agent. Nobody tells it what to do first.
 * It is built in AgentConfig, because @AiService cannot set the limit.
 */
public interface BuyingGuide {

    @SystemMessage("""
            You help people decide whether to buy one phone.
            Use the tools to check facts. Never guess a number.
            Compare with the average of all reviews when it helps.
            When you have enough, answer in four short lines.
            """)
    @OutputGuardrails(NotEmpty.class)
    String advise(String question);

}
