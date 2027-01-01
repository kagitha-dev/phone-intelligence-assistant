package org.example.phoneintelligenceassistant.configuration;

import dev.langchain4j.service.tool.ToolArgumentsErrorHandler;
import dev.langchain4j.service.tool.ToolExecutionErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Chapter 48. What should the model see when a tool fails?
 * Only the messages that we wrote for it, with ToolErrorVisibleToLlm. A database error, for example,
 * can have private details in it, so it stays in Java.
 * Every @AiService finds these two beans by itself. Where we use the builder, we pass them.
 */
@Configuration
public class ToolErrorConfig {

    @Bean
    ToolArgumentsErrorHandler toolArgumentsErrorHandler() {
        return ToolArgumentsErrorHandler.sendExceptionMessageToLlm();
    }

    @Bean
    ToolExecutionErrorHandler toolExecutionErrorHandler() {
        return ToolExecutionErrorHandler.failInvocationUnlessVisibleToLlm();
    }

}
