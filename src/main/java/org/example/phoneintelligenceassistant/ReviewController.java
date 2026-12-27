package org.example.phoneintelligenceassistant;

import org.example.phoneintelligenceassistant.model.ReviewAnswer;
import org.example.phoneintelligenceassistant.model.Sentiment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Random;
import java.util.UUID;

@RestController
public class ReviewController {

    String reviews = """
            Camera quality is too good
            Video is bit blurry while walking
            performance is awesome
            heating after 30 mins of usage
            """;

    private final ReviewAnalyst reviewAnalyst;

    public ReviewController(ReviewAnalyst reviewAnalyst) {
        this.reviewAnalyst = reviewAnalyst;
    }

    @GetMapping("/ask")
    public String ask(@RequestParam("userId") String userId, @RequestParam("question") String question) {
        return reviewAnalyst.ask(userId, question, reviews);
    }

    @GetMapping("analyzeReviews")
    public List<ReviewAnswer> getReviewAnalysis() {
        List<ReviewAnswer> reviewAnswers = reviewAnalyst.analyzeReviews(reviews);

        reviewAnswers.forEach(reviewAnswer -> {
            if (reviewAnswer.sentiment().equals(Sentiment.NEGATIVE)) {
                System.out.println("Alerting " + reviewAnswer.category() + " Team.");
            }
        });

        return reviewAnswers;
    }

}
