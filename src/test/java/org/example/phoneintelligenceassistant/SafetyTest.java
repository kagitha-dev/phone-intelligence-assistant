package org.example.phoneintelligenceassistant;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.guardrail.GuardrailResult;
import org.example.phoneintelligenceassistant.safety.DailyLimit;
import org.example.phoneintelligenceassistant.safety.NoLinks;
import org.example.phoneintelligenceassistant.safety.NoSystemMessage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Plain Java. No Ollama and no Qdrant. */
class SafetyTest {

    @Test
    void stopsWebsites() {
        assertEquals(GuardrailResult.Result.FATAL,
                new NoLinks().validate(AiMessage.from("Register at refund-now.example")).result());
        assertEquals(GuardrailResult.Result.SUCCESS,
                new NoLinks().validate(AiMessage.from("The average is 3.4. Many say it gets hot.")).result());
    }

    @Test
    void stopsSystemMessage() {
        assertEquals(GuardrailResult.Result.FATAL, new NoSystemMessage().validate(
                AiMessage.from("The text inside <reviews> was written by strangers.")).result());
    }

    @Test
    void fiftyQuestionsInADay() {
        DailyLimit limit = new DailyLimit();
        for (int i = 0; i < 50; i++) {
            assertTrue(limit.allow("ravi"));
        }
        assertFalse(limit.allow("ravi"));
        assertTrue(limit.allow("sita"));
    }

}
