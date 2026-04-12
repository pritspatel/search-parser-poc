package com.example.searchparser.parser;

import com.example.searchparser.model.ParseResult;

import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import org.springframework.stereotype.Component;

@Component
public class SchemaMapper {

    public ParseResult map(String rawQuery,
                           String language,
                           String normalizedQuery,
                           String vin,
                           RuleBasedResult rules,
                           NerResult ner,
                           Properties langProps) {
        ParseResult.ParseResultBuilder builder = ParseResult.builder()
            .rawQuery(rawQuery)
            .language(language)
            .vin(vin)
            .make(ner.make())
            .model(ner.model())
            .yearRange(rules.yearRange())
            .priceRange(rules.priceRange())
            .mileageRange(rules.mileageRange())
            .fuelType(rules.fuelType())
            .transmission(rules.transmission())
            .bodyType(ner.bodyType());

        assignColors(builder, ner.rawColors(), normalizedQuery, langProps);

        ParseResult partial = builder.confidence(0.0).build();
        builder.confidence(calculateConfidence(partial));

        return builder.build();
    }

    private void assignColors(ParseResult.ParseResultBuilder builder,
                               List<String> rawColors,
                               String normalizedQuery,
                               Properties props) {
        if (rawColors.isEmpty()) return;

        String interiorKw = props.getProperty("color.interior", "interior");
        String exteriorKw = props.getProperty("color.exterior", "exterior");
        String leatherKw  = props.getProperty("color.leather", "leather");
        String clothKw    = props.getProperty("color.cloth", "cloth");

        String exterior = null;
        String interior = null;

        for (String color : rawColors) {
            boolean isInterior = isInteriorColor(color, normalizedQuery,
                interiorKw, leatherKw, clothKw);
            boolean isExterior = isExteriorColor(color, normalizedQuery, exteriorKw);

            if (isInterior && !isExterior) {
                if (interior == null) interior = color;
            } else {
                // default unqualified colour → exterior first, then interior
                if (exterior == null) {
                    exterior = color;
                } else if (interior == null) {
                    interior = color;
                }
            }
        }

        builder.exteriorBaseColor(exterior).interiorBaseColor(interior);
    }

    private boolean isInteriorColor(String color, String text,
                                    String interiorKw, String leatherKw, String clothKw) {
        int idx = text.indexOf(color);
        if (idx < 0) return false;
        String after  = text.substring(idx + color.length()).trim();
        String before = text.substring(0, idx).trim();
        return matchesAny(after, interiorKw)  || matchesAny(before, interiorKw)
            || matchesAny(after, leatherKw)   || matchesAny(before, leatherKw)
            || matchesAny(after, clothKw)     || matchesAny(before, clothKw);
    }

    private boolean isExteriorColor(String color, String text, String exteriorKw) {
        int idx = text.indexOf(color);
        if (idx < 0) return false;
        String after  = text.substring(idx + color.length()).trim();
        String before = text.substring(0, idx).trim();
        return matchesAny(after, exteriorKw) || matchesAny(before, exteriorKw);
    }

    private boolean matchesAny(String text, String pipeDelimited) {
        if (pipeDelimited == null || pipeDelimited.isBlank()) return false;
        return Arrays.stream(pipeDelimited.split("\\|"))
            .map(String::trim)
            .filter(kw -> !kw.isEmpty())
            .anyMatch(kw -> text.equals(kw) || text.startsWith(kw + " ")
                || text.contains(" " + kw));
    }

    private double calculateConfidence(ParseResult r) {
        int total = 11;
        int matched = 0;
        if (r.getVin()               != null) matched++;
        if (r.getMake()              != null) matched++;
        if (r.getModel()             != null) matched++;
        if (r.getYearRange()         != null) matched++;
        if (r.getExteriorBaseColor() != null) matched++;
        if (r.getInteriorBaseColor() != null) matched++;
        if (r.getPriceRange()        != null) matched++;
        if (r.getMileageRange()      != null) matched++;
        if (r.getFuelType()          != null) matched++;
        if (r.getTransmission()      != null) matched++;
        if (r.getBodyType()          != null) matched++;
        return Math.round((double) matched / total * 100.0) / 100.0;
    }
}
