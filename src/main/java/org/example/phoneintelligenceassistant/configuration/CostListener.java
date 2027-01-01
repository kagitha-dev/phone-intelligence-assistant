package org.example.phoneintelligenceassistant.configuration;

import dev.langchain4j.model.chat.listener.ChatModelErrorContext;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelRequestContext;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;
import dev.langchain4j.model.output.TokenUsage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Chapter 58. One line in the log for each call to the model: time, tokens and cost.
 * Gemma on your laptop is free, so the prices are 0 until you change them in application.properties.
 */
@Component
public class CostListener implements ChatModelListener {

    private static final Logger log = LoggerFactory.getLogger(CostListener.class);

    private final double inputPrice;

    private final double outputPrice;

    public CostListener(@Value("${price.input-per-million:0}") double inputPrice,
                        @Value("${price.output-per-million:0}") double outputPrice) {
        this.inputPrice = inputPrice;
        this.outputPrice = outputPrice;
    }

    @Override
    public void onRequest(ChatModelRequestContext context) {
        context.attributes().put("start", System.currentTimeMillis());
    }

    @Override
    public void onResponse(ChatModelResponseContext context) {
        long start = (long) context.attributes().get("start");
        long time = System.currentTimeMillis() - start;

        TokenUsage usage = context.chatResponse().tokenUsage();
        if (usage == null || usage.inputTokenCount() == null || usage.outputTokenCount() == null) {
            log.info("{} ms, no token count", time);
            return;
        }

        double cost = (usage.inputTokenCount() * inputPrice
                + usage.outputTokenCount() * outputPrice) / 1_000_000;

        log.info("{} ms, in {}, out {}, ${}", time, usage.inputTokenCount(),
                usage.outputTokenCount(), String.format("%.6f", cost));
    }

    @Override
    public void onError(ChatModelErrorContext context) {
        log.error("Call failed: {}", context.error().getMessage());
    }

}
