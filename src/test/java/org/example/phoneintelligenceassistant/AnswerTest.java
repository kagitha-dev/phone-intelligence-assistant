package org.example.phoneintelligenceassistant;

import org.example.phoneintelligenceassistant.model.Verdict;
import org.example.phoneintelligenceassistant.service.ReviewSearchService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Chapter 57, second check: the 20 questions, with a score. Needs Ollama and Qdrant.
 * The questions are in src/test/resources/questions.csv.
 * MUST: the answer must have one of these words, with | between them. CHECK: another call to the model decides.
 */
@Tag("ai")
@SpringBootTest
class AnswerTest {

    // Write your own number here after the first run, and raise it as the app gets better.
    private static final int LOWEST_SCORE = 14;

    @Autowired
    ReviewSearchService searchService;

    @Autowired
    ReviewAnalyst reviewAnalyst;

    @Autowired
    AnswerChecker answerChecker;

    @Test
    void twentyQuestions() throws Exception {
        List<String> lines = new ClassPathResource("questions.csv")
                .getContentAsString(StandardCharsets.UTF_8).lines().skip(1).toList();

        int passed = 0;
        List<String> report = new ArrayList<>();
        for (String line : lines) {
            String[] parts = line.split(";", -1);
            String problem = problemWith(parts[0], parts[1], parts[2]);
            if (problem == null) {
                passed++;
            }
            report.add((problem == null ? "PASS  " : "FAIL  ") + parts[0]
                    + (problem == null ? "" : "\n        " + problem));
        }

        String score = passed + " of " + lines.size();
        String text = String.join("\n", report) + "\n\nSCORE: " + score;
        System.out.println(text);
        Files.writeString(Path.of("target", "score.txt"), text);   // easier to find than in the log
        assertTrue(passed >= LOWEST_SCORE, "Only " + score);
    }

    private String problemWith(String question, String how, String expected) {
        try {
            List<String> reviews = searchService.searchReviews(question);

            // A new user for each question. Otherwise, one test goes into the memory of the next.
            String answer = reviewAnalyst.ask(UUID.randomUUID().toString(), question, reviews);

            if (how.equals("MUST")) {
                String text = answer.toLowerCase().replace('’', '\'');
                boolean found = Arrays.stream(expected.toLowerCase().split("\\|")).anyMatch(text::contains);
                return found ? null : "Wanted \"" + expected + "\", got: " + answer;
            }
            Verdict verdict = answerChecker.check(reviews, question, answer);
            return verdict.supported() ? null : verdict.reason() + " | Answer: " + answer;
        } catch (RuntimeException e) {
            return "Error: " + e.getMessage();
        }
    }

}
