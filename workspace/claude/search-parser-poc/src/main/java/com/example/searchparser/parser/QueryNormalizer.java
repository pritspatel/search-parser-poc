package com.example.searchparser.parser;

import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class QueryNormalizer {

    // Matches "30k", "30K", "2.5k" — but NOT a word like "tank" (requires word boundary after)
    private static final Pattern K_SUFFIX =
        Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*[kK]\\b");

    // Matches comma-grouped numbers: "30,000" or "1,234,567"
    private static final Pattern COMMA_NUMBER =
        Pattern.compile("(\\d{1,3}(?:,\\d{3})+)");

    // Matches space-grouped European numbers: "30 000" or "1 234 567"
    // Only when all groups are exactly 3 digits except the first
    private static final Pattern SPACE_NUMBER =
        Pattern.compile("(?<![\\d])([1-9]\\d{0,2}(?:\\s\\d{3})+)(?![\\d])");

    // Currency symbols to strip (leave the number, preserve surrounding spaces)
    private static final Pattern CURRENCY_SYMBOL =
        Pattern.compile("[$€£]");

    public String normalize(String query, String language) {
        if (query == null || query.isBlank()) return "";
        // language is reserved for Stage 2+ (locale-specific token handling); unused in Stage 1
        String s = query.toLowerCase().trim();

        // Strip currency symbols first (so "$30,000" becomes "30,000" before comma stripping)
        s = CURRENCY_SYMBOL.matcher(s).replaceAll("");

        // Normalise European space-separated numbers ("30 000" → "30000")
        // Must run before k-suffix to avoid false matches
        Matcher spaceMatcher = SPACE_NUMBER.matcher(s);
        StringBuffer sb1 = new StringBuffer();
        while (spaceMatcher.find()) {
            spaceMatcher.appendReplacement(sb1, spaceMatcher.group(1).replace(" ", ""));
        }
        spaceMatcher.appendTail(sb1);
        s = sb1.toString();

        // Normalise comma-separated numbers ("30,000" → "30000")
        s = COMMA_NUMBER.matcher(s).replaceAll(mr -> mr.group(1).replace(",", ""));

        // Expand k/K suffix ("30k" → "30000", "2.5k" → "2500")
        Matcher kMatcher = K_SUFFIX.matcher(s);
        StringBuffer sb2 = new StringBuffer();
        while (kMatcher.find()) {
            double val = Double.parseDouble(kMatcher.group(1));
            kMatcher.appendReplacement(sb2, String.valueOf((long) (val * 1000)));
        }
        kMatcher.appendTail(sb2);
        s = sb2.toString();

        // Collapse multiple spaces
        s = s.replaceAll("\\s{2,}", " ").trim();

        return s;
    }
}
