package org.example.phoneintelligenceassistant;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import org.example.phoneintelligenceassistant.model.ReviewAnswer;

import java.util.List;

import static dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT;

/**
 * Chapter 44. Reads many reviews, and fills one form for each.
 * <p>
 * This method has no @MemoryId. With the normal @AiService, it would still get our chat memory,
 * and every call would carry the reviews of the earlier calls. EXPLICIT means: give it only
 * what is named here, so no memory and no tools.
 */
@AiService(wiringMode = EXPLICIT, chatModel = "ollamaChatModel")
public interface ReviewSorter {

    @SystemMessage("You read phone reviews. Use only what the reviews say.")
    @UserMessage("Reviews: {{reviews}}")
    List<ReviewAnswer> analyzeReviews(@V("reviews") String reviews);

}
