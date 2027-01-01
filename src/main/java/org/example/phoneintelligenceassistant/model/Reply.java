package org.example.phoneintelligenceassistant.model;

import java.util.List;

/** The answer, and the reviews it came from, so that people can check by themselves. */
public record Reply(String answer, List<String> reviews) {
}
