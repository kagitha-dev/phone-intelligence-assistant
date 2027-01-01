package org.example.phoneintelligenceassistant.service;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.exception.ToolErrorVisibleToLlm;
import org.example.phoneintelligenceassistant.model.Review;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.Arrays;
import java.util.List;

@Component
public class ReviewTools {

    private final Review[] reviews;

    private final ReviewSearchService searchService;

    public ReviewTools(JsonMapper jsonMapper,
                       @Value("classpath:reviews.json") Resource resource,
                       ReviewSearchService searchService) throws Exception {
        reviews = jsonMapper.readValue(resource.getInputStream(), Review[].class);
        this.searchService = searchService;
    }

    @Tool("Returns average of rating for all reviews")
    public double getAverageOfRatingsOfAllReviews() {

        System.out.println("Getting average of ratings for all reviews");
        return Arrays.stream(reviews).mapToInt(Review::rating).average().orElse(0);

    }

    @Tool("Returns count of reviews that has a given rating")
    public long getReviewsCountByRating(@P("rating from 1 - 5") int rating) {
        System.out.println("Getting count of reviews for given rating " + rating);

        // The model can ask for a rating of 7. This message goes back to it,
        // and it usually corrects itself and asks again.
        if (rating < 1 || rating > 5) {
            throw ToolErrorVisibleToLlm.from("Rating must be from 1 to 5");
        }

        return Arrays.stream(reviews).filter(review -> review.rating() == rating).count();
    }

    @Tool("Finds the 10 reviews closest in meaning to a topic")
    public List<String> searchReviews(@P("topic, like: battery at night") String topic) {
        System.out.println("Searching reviews about " + topic);
        return searchService.findClosest(topic, 10).stream()
                .map(match -> match.embedded().text())
                .toList();
    }

    @Tool("Average rating given by the 100 reviews closest to a topic")
    public double averageRatingFor(@P("topic, like: gaming heat") String topic) {
        System.out.println("Getting average rating for reviews about " + topic);
        return searchService.findClosest(topic, 100).stream()
                .mapToInt(match -> ratingOf(match.embeddingId()))
                .average().orElse(0);
    }

    // Review 1 is at place 0 in the array.
    private int ratingOf(String id) {
        return reviews[Integer.parseInt(id) - 1].rating();
    }

}
