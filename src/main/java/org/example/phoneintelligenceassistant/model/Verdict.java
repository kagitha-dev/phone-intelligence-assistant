package org.example.phoneintelligenceassistant.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** The reason comes first. So the model has to look at the reviews before it says true or false. */
public record Verdict(
        @JsonProperty(required = true) String reason,
        @JsonProperty(required = true) boolean supported
) {
}
