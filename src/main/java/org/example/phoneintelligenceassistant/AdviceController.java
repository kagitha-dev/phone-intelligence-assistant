package org.example.phoneintelligenceassistant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Chapter 50. Example: /advise?question=I play BGMI two hours a day. Should I buy it? */
@RestController
public class AdviceController {

    private static final Logger log = LoggerFactory.getLogger(AdviceController.class);

    private final BuyingGuide buyingGuide;

    public AdviceController(BuyingGuide buyingGuide) {
        this.buyingGuide = buyingGuide;
    }

    @GetMapping("/advise")
    public String advise(@RequestParam("question") String question) {
        try {
            return buyingGuide.advise(question);
        } catch (RuntimeException e) {
            // It went around more than 10 times, or the model did not answer.
            log.error("The agent could not finish", e);
            return "I could not finish this one. Please ask a smaller question.";
        }
    }

}
