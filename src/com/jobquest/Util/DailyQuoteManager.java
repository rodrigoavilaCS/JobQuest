package com.jobquest.Util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;


//TODO EXPANSION: You could eventually
// tie quote themes to achievement progress (e.g. interview quotes for users getting interviews)
// add quote history or “favorite quote” saving
// even create a quote-of-the-week for all users if going server-side

public class DailyQuoteManager {
    private static final String CACHE_FILE = "quote_cache.txt";

    private static final List<String> quotes = Arrays.asList(
            "Success is the sum of small efforts, repeated daily.",
            "Opportunities don't happen. You create them.",
            "Don't watch the clock; do what it does. Keep going.",
            "Your future depends on what you do today.",
            "Push yourself, because no one else is going to do it for you.",
            "The only way to do great work is to love what you do.",
            "Success doesn’t come from what you do occasionally, but from what you do consistently.",
            "Dream big, work hard, stay focused.",
            "The harder you work for something, the greater you’ll feel when you achieve it.",
            "Don’t limit your challenges. Challenge your limits.",
            "Believe you can, and you’re halfway there.",
            "Failure is not the opposite of success; it’s part of success.",
            "What you get by achieving your goals is not as important as what you become by achieving them.",
            "Success is not the absence of obstacles, but the courage to push through.",
            "Keep applying. Keep growing.",
            "Do one thing today your future self will thank you for.",
            "Consistency beats intensity.",
            "You don’t have to be great to start, but you have to start to be great."
    );

    public static String getQuoteForToday() {
        LocalDate today = LocalDate.now();

        // Check cache file
        try {
            if (Files.exists(Paths.get(CACHE_FILE))) {
                List<String> lines = Files.readAllLines(Paths.get(CACHE_FILE));
                if (lines.size() >= 2) {
                    LocalDate cachedDate = LocalDate.parse(lines.get(0));
                    String cachedQuote = lines.get(1);
                    if (cachedDate.equals(today)) {
                        return cachedQuote;
                    }
                }
                else {
                    return "It takes courage to grow up and become who you really are.";
                }
            }
        } catch (IOException ignored) {}

        // Pick a new quote
        String newQuote = quotes.get(new Random().nextInt(quotes.size()));

        // Save to cache
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(CACHE_FILE))) {
            writer.write(today.toString());
            writer.newLine();
            writer.write(newQuote);
        } catch (IOException e) {
            System.err.println("Failed to save quote cache: " + e.getMessage());
        }

        return newQuote;
    }
}
