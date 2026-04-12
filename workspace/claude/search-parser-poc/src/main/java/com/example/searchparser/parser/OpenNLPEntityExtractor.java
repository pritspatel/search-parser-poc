package com.example.searchparser.parser;

import opennlp.tools.dictionary.Dictionary;
import opennlp.tools.namefind.DictionaryNameFinder;
import opennlp.tools.util.Span;
import opennlp.tools.tokenize.WhitespaceTokenizer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Component
public class OpenNLPEntityExtractor {

    private final Map<String, Dictionary> sharedDictionaries;
    private final Map<String, Map<String, Dictionary>> langDictionaries;

    public OpenNLPEntityExtractor(@Qualifier("sharedDictionaries") Map<String, Dictionary> sharedDictionaries,
                                   @Qualifier("langDictionaries") Map<String, Map<String, Dictionary>> langDictionaries) {
        this.sharedDictionaries = sharedDictionaries;
        this.langDictionaries = langDictionaries;
    }

    public NerResult extract(String normalized, String language) {
        if (normalized == null || normalized.isBlank()) {
            return new NerResult(null, null, List.of(), null);
        }

        Map<String, Dictionary> langDicts = langDictionaries.getOrDefault(language,
            langDictionaries.get("en"));

        String[] tokens = WhitespaceTokenizer.INSTANCE.tokenize(normalized);

        String make = findFirst(tokens, sharedDictionaries.get("makes"));
        String model = findFirst(tokens, sharedDictionaries.get("models"));
        List<String> colors = findAll(tokens, langDicts.get("colors"));
        String bodyType = findFirst(tokens, langDicts.get("body-types"));

        return new NerResult(make, model, colors, bodyType);
    }

    private String findFirst(String[] tokens, Dictionary dict) {
        if (dict == null) return null;
        DictionaryNameFinder finder = new DictionaryNameFinder(dict);
        Span[] spans = finder.find(tokens);
        if (spans.length == 0) return null;
        // Join tokens in span back to a string
        return String.join(" ", Arrays.copyOfRange(tokens, spans[0].getStart(), spans[0].getEnd()));
    }

    private List<String> findAll(String[] tokens, Dictionary dict) {
        if (dict == null) return List.of();
        DictionaryNameFinder finder = new DictionaryNameFinder(dict);
        Span[] spans = finder.find(tokens);
        List<String> results = new ArrayList<>();
        for (Span span : spans) {
            results.add(String.join(" ", Arrays.copyOfRange(tokens, span.getStart(), span.getEnd())));
        }
        return results;
    }
}
