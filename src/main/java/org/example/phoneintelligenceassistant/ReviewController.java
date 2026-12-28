package org.example.phoneintelligenceassistant;

import org.example.phoneintelligenceassistant.model.ReviewAnswer;
import org.example.phoneintelligenceassistant.model.Sentiment;
import org.example.phoneintelligenceassistant.service.ReviewSearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Random;
import java.util.UUID;

@RestController
public class ReviewController {

    private final ReviewAnalyst reviewAnalyst;

    private final ReviewSearchService reviewSearchService;

    public ReviewController(ReviewAnalyst reviewAnalyst, ReviewSearchService reviewSearchService) {
        this.reviewAnalyst = reviewAnalyst;
        this.reviewSearchService = reviewSearchService;
    }

    @GetMapping("/ask")
    public String ask(@RequestParam("userId") String userId, @RequestParam("question") String question) {

        List<String> reviews = reviewSearchService.searchReviews(question);

        return reviewAnalyst.ask(userId, question, reviews);
    }

    @GetMapping("analyzeReviews")
    public List<ReviewAnswer> getReviewAnalysis() {
        String reviews = "";
        List<ReviewAnswer> reviewAnswers = reviewAnalyst.analyzeReviews(reviews);

        reviewAnswers.forEach(reviewAnswer -> {
            if (reviewAnswer.sentiment().equals(Sentiment.NEGATIVE)) {
                System.out.println("Alerting " + reviewAnswer.category() + " Team.");
            }
        });

        return reviewAnswers;
    }

}
