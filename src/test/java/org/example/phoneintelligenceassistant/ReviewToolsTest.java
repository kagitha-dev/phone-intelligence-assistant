package org.example.phoneintelligenceassistant;

import dev.langchain4j.exception.ToolErrorVisibleToLlmException;
import org.example.phoneintelligenceassistant.service.ReviewTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Plain Java. No Ollama and no Qdrant, so it runs in a second. */
class ReviewToolsTest {

    private ReviewTools tools;

    @BeforeEach
    void setUp() throws Exception {
        tools = new ReviewTools(JsonMapper.builder().build(), new ClassPathResource("reviews.json"), null);
    }

    @Test
    void counts() {
        assertEquals(400, tools.getReviewsCountByRating(5));
        assertEquals(111, tools.getReviewsCountByRating(1));
    }

    @Test
    void averageOfAll() {
        assertEquals(3.418, tools.getAverageOfRatingsOfAllReviews(), 0.001);
    }

    @Test
    void refusesSevenStars() {
        assertThrows(ToolErrorVisibleToLlmException.class, () -> tools.getReviewsCountByRating(7));
    }

}
