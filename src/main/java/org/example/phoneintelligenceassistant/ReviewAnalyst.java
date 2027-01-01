package org.example.phoneintelligenceassistant;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import org.example.phoneintelligenceassistant.model.ReviewAnswer;

import java.util.List;

@AiService
@SystemMessage("""
                You are phone intelligence assistant, 
                You ALWAYS give response based on the reviews and questions asked
                
                provide in below format
                Summary: answer to the question

                For any questions that user asked about average of ratings for all reviews, count of reviews by rating then MUST use tools
                
                NOTE: IF ANY QUESTION NOT RELATED TO THE PHONE OR REVIEWS, THEN SAY 'PLEASE ASK ABOUT PHONE REVIEWS'
                
                Reviews: {{reviews}}
                """)
public interface ReviewAnalyst {

    @UserMessage("""
                Question: {{question}}
               """)
    String ask(@MemoryId String userId, @V("question") String question, @V("reviews") List<String> reviews);



    @SystemMessage("""
            You are phone review analyst
            always RESPONSE BASED ON THE REVIEWS PROVIDED            
            """)
    @UserMessage("""
            Reviews: {{reviews}}
            """)
    List<ReviewAnswer> analyzeReviews(@V("reviews") String reviews);
}
