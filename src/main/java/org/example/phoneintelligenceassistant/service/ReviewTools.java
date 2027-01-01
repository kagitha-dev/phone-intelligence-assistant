package org.example.phoneintelligenceassistant.service;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.example.phoneintelligenceassistant.model.Review;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.Arrays;

@Component
public class ReviewTools {

    Review[] reviews;

    public ReviewTools(JsonMapper jsonMapper,
                       @Value("classpath:reviews.json")Resource resource) throws Exception {
        reviews = jsonMapper.readValue(resource.getInputStream(), Review[].class);
    }

    @Tool("Returns average of rating for all reviews")
    public double getAverageOfRatingsOfAllReviews() {

        System.out.println("GEtting average of ratings for all reviews");
        return Arrays.stream(reviews).mapToInt(Review::rating).average().orElse(0);

    }

    @Tool("Returns count of reviews that has a given rating")
    public long getReviewsCountByRating(@P("rating from 1 - 5") int rating) {
        System.out.println("Getting count of reviews for given rating " + rating);
        return Arrays.stream(reviews).filter(review -> review.rating() == rating).count();
    }

}
