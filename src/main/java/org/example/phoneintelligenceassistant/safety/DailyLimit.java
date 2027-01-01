package org.example.phoneintelligenceassistant.safety;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Chapter 60. 50 questions for each user in a day.
 * It is a simple one: it forgets on a restart, and never removes old days.
 * With more than one server, keep the count in Redis.
 */
@Component
public class DailyLimit {

    private final Map<String, Integer> used = new ConcurrentHashMap<>();

    public boolean allow(String userId) {
        String key = userId + " " + LocalDate.now();
        return used.merge(key, 1, Integer::sum) <= 50;
    }

}
