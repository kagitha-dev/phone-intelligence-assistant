package org.example.phoneintelligenceassistant.safety;

import dev.langchain4j.guardrail.OutputGuardrailException;
import org.example.phoneintelligenceassistant.model.Reply;
import org.example.phoneintelligenceassistant.service.ReviewSearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Chapters 59 and 60. The same /ask, ready for strangers.
 * Example: /safe-ask?userId=ravi&question=Does this phone get hot?
 * <p>
 * Before real users come, take the user from the login, and not from the URL. Add Spring Security,
 * put "Principal user" in place of the userId parameter, and use user.getName().
 */
@RestController
public class SafeReviewController {

    private static final Logger log = LoggerFactory.getLogger(SafeReviewController.class);

    private final SafeReviewAnalyst reviewAnalyst;

    private final ReviewSearchService searchService;

    private final DailyLimit dailyLimit;

    public SafeReviewController(SafeReviewAnalyst reviewAnalyst, ReviewSearchService searchService,
                                DailyLimit dailyLimit) {
        this.reviewAnalyst = reviewAnalyst;
        this.searchService = searchService;
        this.dailyLimit = dailyLimit;
    }

    @GetMapping("/safe-ask")
    public Reply ask(@RequestParam("userId") String userId, @RequestParam("question") String question) {

        if (question.length() > 500) {
            return new Reply("Please ask a shorter question.", List.of());
        }
        if (!dailyLimit.allow(userId)) {
            return new Reply("That's enough for today. Come back tomorrow.", List.of());
        }

        // We search here to show the reviews below the answer. The retriever searches again by itself.
        List<String> reviews = searchService.searchReviews(question);
        try {
            return new Reply(reviewAnalyst.ask(userId, question), reviews);
        } catch (OutputGuardrailException e) {
            // Don't show the reviews either. One of them may be the bad one.
            log.warn("An answer was stopped: {}", e.getMessage());
            return new Reply("I can't show this answer. Please ask in another way.", List.of());
        } catch (RuntimeException e) {
            log.error("The model did not answer", e);
            return new Reply("I can't write an answer now. These reviews may help you.", reviews);
        }
    }

}
