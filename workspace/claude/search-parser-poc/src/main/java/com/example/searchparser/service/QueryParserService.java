package com.example.searchparser.service;

import com.example.searchparser.model.ParseRequest;
import com.example.searchparser.model.ParseResult;
import com.example.searchparser.parser.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Properties;

@Service
public class QueryParserService {

    private final QueryNormalizer normalizer;
    private final RuleBasedExtractor ruleExtractor;
    private final OpenNLPEntityExtractor entityExtractor;
    private final SchemaMapper schemaMapper;
    private final Map<String, Properties> keywordsByLanguage;

    public QueryParserService(QueryNormalizer normalizer,
                               RuleBasedExtractor ruleExtractor,
                               OpenNLPEntityExtractor entityExtractor,
                               SchemaMapper schemaMapper,
                               @Qualifier("keywordsByLanguage") Map<String, Properties> keywordsByLanguage) {
        this.normalizer = normalizer;
        this.ruleExtractor = ruleExtractor;
        this.entityExtractor = entityExtractor;
        this.schemaMapper = schemaMapper;
        this.keywordsByLanguage = keywordsByLanguage;
    }

    public ParseResult parse(ParseRequest request) {
        String lang = request.getLanguage() != null ? request.getLanguage() : "en";

        // Stage 1: VIN from original (before normalisation loses uppercase)
        String vin = ruleExtractor.extractVin(request.getQuery());

        // Stage 2: Normalise
        String normalized = normalizer.normalize(request.getQuery(), lang);

        // Stage 3: Rule-based extraction (on normalised query)
        RuleBasedResult rules = ruleExtractor.extract(normalized, lang);

        // Stage 4: NER extraction (on normalised query)
        NerResult ner = entityExtractor.extract(normalized, lang);

        // Stage 5: Merge into ParseResult
        Properties langProps = keywordsByLanguage.getOrDefault(lang,
            keywordsByLanguage.get("en"));

        return schemaMapper.map(request.getQuery(), lang, normalized, vin, rules, ner, langProps);
    }
}
