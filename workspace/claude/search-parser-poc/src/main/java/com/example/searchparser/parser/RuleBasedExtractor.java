package com.example.searchparser.parser;

import com.example.searchparser.model.AttributeRange;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class RuleBasedExtractor {

    private static final Pattern VIN_PATTERN =
        Pattern.compile("\\b([A-HJ-NPR-Z0-9]{17})\\b", Pattern.CASE_INSENSITIVE);

    private static final Pattern YEAR_SINGLE =
        Pattern.compile("\\b((?:19|20)\\d{2})\\b");
    private static final Pattern YEAR_HYPHEN_RANGE =
        Pattern.compile("\\b((?:19|20)\\d{2})[–-]((?:19|20)\\d{2})\\b");

    private final Map<String, Properties> keywordsByLanguage;

    public RuleBasedExtractor(@Qualifier("keywordsByLanguage") Map<String, Properties> keywordsByLanguage) {
        this.keywordsByLanguage = keywordsByLanguage;
    }

    /** Extract VIN from the original (pre-normalised) query. */
    public String extractVin(String originalQuery) {
        if (originalQuery == null || originalQuery.isBlank()) return null;
        Matcher m = VIN_PATTERN.matcher(originalQuery);
        return m.find() ? m.group(1).toUpperCase() : null;
    }

    /** Extract all rule-based attributes from a normalised query. */
    public RuleBasedResult extract(String normalized, String language) {
        if (normalized == null || normalized.isBlank()) {
            return new RuleBasedResult(null, null, null, null, null, null);
        }
        Properties props = keywordsByLanguage.getOrDefault(language,
            keywordsByLanguage.get("en"));

        // VIN extraction also works on normalised query (uppercase result returned)
        String vin = extractVin(normalized);

        return new RuleBasedResult(
            vin,
            extractPriceRange(normalized, props),
            extractYearRange(normalized, props),
            extractMileageRange(normalized, props),
            extractFuelType(normalized, props),
            extractTransmission(normalized, props)
        );
    }

    private AttributeRange extractPriceRange(String text, Properties props) {
        String betweenKw = alt(props, "price.between");
        String andKw     = alt(props, "price.and");
        String aroundKw  = alt(props, "price.around");
        String underKw   = alt(props, "price.under");
        String overKw    = alt(props, "price.over");

        // between X and Y  (most specific — check first)
        Pattern between = Pattern.compile(
            "\\b(?:" + betweenKw + ")\\s+(\\d+)\\s+(?:" + andKw + ")\\s+(\\d+)\\b");
        Matcher m = between.matcher(text);
        if (m.find()) return new AttributeRange(Integer.parseInt(m.group(1)),
                                                Integer.parseInt(m.group(2)));

        // around X  → ±10%
        Pattern around = Pattern.compile("\\b(?:" + aroundKw + ")\\s+(\\d+)\\b");
        m = around.matcher(text);
        if (m.find()) {
            int v = Integer.parseInt(m.group(1));
            return new AttributeRange((int)(v * 0.9), (int)(v * 1.1));
        }

        // under / less than X
        Pattern under = Pattern.compile("\\b(?:" + underKw + ")\\s+(\\d+)\\b");
        m = under.matcher(text);
        if (m.find()) return new AttributeRange(null, Integer.parseInt(m.group(1)));

        // over / more than X
        Pattern over = Pattern.compile("\\b(?:" + overKw + ")\\s+(\\d+)\\b");
        m = over.matcher(text);
        if (m.find()) return new AttributeRange(Integer.parseInt(m.group(1)), null);

        return null;
    }

    private AttributeRange extractYearRange(String text, Properties props) {
        String newerKw  = alt(props, "year.newer");
        String beforeKw = alt(props, "year.before");

        // hyphen/en-dash range: 2018-2022
        Matcher m = YEAR_HYPHEN_RANGE.matcher(text);
        if (m.find()) return new AttributeRange(
            Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)));

        // newer than / after YEAR
        Pattern newer = Pattern.compile("\\b(?:" + newerKw + ")\\s+((?:19|20)\\d{2})\\b");
        m = newer.matcher(text);
        if (m.find()) return new AttributeRange(Integer.parseInt(m.group(1)), null);

        // before YEAR
        Pattern before = Pattern.compile("\\b(?:" + beforeKw + ")\\s+((?:19|20)\\d{2})\\b");
        m = before.matcher(text);
        if (m.find()) return new AttributeRange(null, Integer.parseInt(m.group(1)));

        // single year
        m = YEAR_SINGLE.matcher(text);
        if (m.find()) {
            int y = Integer.parseInt(m.group(1));
            return new AttributeRange(y, y);
        }
        return null;
    }

    private AttributeRange extractMileageRange(String text, Properties props) {
        String lowKw   = alt(props, "mileage.low");
        String highKw  = alt(props, "mileage.high");
        String underKw = alt(props, "price.under"); // reuse price.under keywords
        String unitKw  = alt(props, "mileage.unit");

        if (Pattern.compile("\\b(?:" + lowKw + ")\\b").matcher(text).find())
            return new AttributeRange(null, 50000);

        if (Pattern.compile("\\b(?:" + highKw + ")\\b").matcher(text).find())
            return new AttributeRange(100000, null);

        Pattern underMileage = Pattern.compile(
            "\\b(?:" + underKw + ")\\s+(\\d+)\\s*(?:" + unitKw + ")?\\b");
        Matcher m = underMileage.matcher(text);
        if (m.find()) return new AttributeRange(null, Integer.parseInt(m.group(1)));

        return null;
    }

    private String extractFuelType(String text, Properties props) {
        String[][] types = {
            {"fuel.electric"}, {"fuel.hybrid"}, {"fuel.diesel"}, {"fuel.petrol"}
        };
        for (String[] entry : types) {
            String kw = alt(props, entry[0]);
            if (kw.isBlank()) continue;
            // UNICODE_CHARACTER_CLASS makes \b Unicode-aware (handles é, è, etc.)
            Pattern p = Pattern.compile("\\b(?:" + kw + ")\\b",
                Pattern.UNICODE_CHARACTER_CLASS);
            Matcher m = p.matcher(text);
            if (m.find()) return m.group();
        }
        return null;
    }

    private String extractTransmission(String text, Properties props) {
        String autoKw   = alt(props, "transmission.automatic");
        String manualKw = alt(props, "transmission.manual");
        // Check automatic first (longer match avoids "auto" in "automatic" issues)
        // UNICODE_CHARACTER_CLASS makes \b Unicode-aware
        Pattern autoP = Pattern.compile("\\b(?:" + autoKw + ")\\b",
            Pattern.UNICODE_CHARACTER_CLASS);
        Matcher m = autoP.matcher(text);
        if (m.find()) return m.group();
        Pattern manualP = Pattern.compile("\\b(?:" + manualKw + ")\\b",
            Pattern.UNICODE_CHARACTER_CLASS);
        m = manualP.matcher(text);
        if (m.find()) return m.group();
        return null;
    }

    /** Converts pipe-delimited property value to a regex alternation of quoted tokens. */
    private String alt(Properties props, String key) {
        String value = props.getProperty(key, "");
        return Arrays.stream(value.split("\\|"))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .map(Pattern::quote)
            .collect(Collectors.joining("|"));
    }
}
