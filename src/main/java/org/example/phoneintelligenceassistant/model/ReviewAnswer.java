package org.example.phoneintelligenceassistant.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ReviewAnswer(
       @JsonProperty(required = true) Category category,
       @JsonProperty(required = true) Sentiment sentiment,
       @JsonProperty(required = true) String summary
) {
}
