package org.example.phoneintelligenceassistant.safety;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.guardrail.OutputGuardrail;
import dev.langchain4j.guardrail.OutputGuardrailResult;

/**
 * A small model sometimes calls a tool, gets the result, and then says nothing at all.
 * This sends it one more message and asks again. After a few tries, it gives up with an error.
 */
public class NotEmpty implements OutputGuardrail {

    @Override
    public OutputGuardrailResult validate(AiMessage answer) {
        if (answer.text() == null || answer.text().isBlank()) {
            return reprompt("The answer is empty",
                    "Your answer was empty. Use what you have now, and answer my question in one to three short sentences.");
        }
        return success();
    }

}
