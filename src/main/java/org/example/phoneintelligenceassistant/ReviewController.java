package org.example.phoneintelligenceassistant;

import org.example.phoneintelligenceassistant.model.ReviewAnswer;
import org.example.phoneintelligenceassistant.model.Sentiment;
import org.example.phoneintelligenceassistant.service.ReviewSearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ReviewController {

    private final ReviewAnalyst reviewAnalyst;

    private final ReviewSorter reviewSorter;

    private final ReviewSearchService reviewSearchService;

    public ReviewController(ReviewAnalyst reviewAnalyst, ReviewSorter reviewSorter,
                            ReviewSearchService reviewSearchService) {
        this.reviewAnalyst = reviewAnalyst;
        this.reviewSorter = reviewSorter;
        this.reviewSearchService = reviewSearchService;
    }

    @GetMapping("/ask")
    public String ask(@RequestParam("userId") String userId, @RequestParam("question") String question) {

        List<String> reviews = reviewSearchService.searchReviews(question);

        return reviewAnalyst.ask(userId, question, reviews);
    }

    // Example: /analyzeReviews?topic=phone heats while gaming
    @GetMapping("/analyzeReviews")
    public List<ReviewAnswer> getReviewAnalysis(
            @RequestParam(name = "topic", defaultValue = "phone heats while gaming") String topic) {

        String reviews = String.join("\n", reviewSearchService.searchReviews(topic));
        List<ReviewAnswer> reviewAnswers = reviewSorter.analyzeReviews(reviews);

        reviewAnswers.forEach(reviewAnswer -> {
            if (reviewAnswer.sentiment().equals(Sentiment.NEGATIVE)) {
                System.out.println("Alerting " + reviewAnswer.category() + " Team.");
            }
        });

        return reviewAnswers;
    }

}
