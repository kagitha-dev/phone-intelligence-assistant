package org.example.phoneintelligenceassistant.safety;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.guardrail.OutputGuardrail;
import dev.langchain4j.guardrail.OutputGuardrailResult;

import java.util.regex.Pattern;

/** Chapter 59. Our app never needs to give a website. If there is one in the answer, something is wrong. */
public class NoLinks implements OutputGuardrail {

    private static final Pattern SITE = Pattern.compile("[\\w-]+\\.[a-z]{2,}");

    @Override
    public OutputGuardrailResult validate(AiMessage answer) {
        String text = answer.text().toLowerCase();
        return SITE.matcher(text).find()
                ? fatal("The answer has a website in it") : success();
    }

}
