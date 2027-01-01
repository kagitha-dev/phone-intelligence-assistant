package org.example.phoneintelligenceassistant;

import org.example.phoneintelligenceassistant.service.ReviewSearchService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.regex.Pattern;

import static java.util.regex.Pattern.CASE_INSENSITIVE;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Chapter 57, first check: did the right reviews come? Needs Ollama and Qdrant. */
@Tag("ai")
@SpringBootTest
class SearchTest {

    @Autowired
    ReviewSearchService searchService;

    @ParameterizedTest
    @CsvSource({
            "Does this phone get hot?,  hot|warm|heat|burn",
            "How is the battery?,       battery|charge|charging",
            "Is the camera good?,       camera|photo|picture"
    })
    void rightReviewsCome(String question, String words) {
        Pattern pattern = Pattern.compile(words, CASE_INSENSITIVE);

        long good = searchService.searchReviews(question).stream()
                .filter(review -> pattern.matcher(review).find()).count();

        assertTrue(good >= 7, question + " brought only " + good);
    }

}
