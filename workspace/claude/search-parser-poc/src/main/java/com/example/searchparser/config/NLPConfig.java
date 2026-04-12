package com.example.searchparser.config;

import opennlp.tools.dictionary.Dictionary;
import opennlp.tools.util.StringList;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

@Configuration
public class NLPConfig {

    private static final List<String> LANGUAGES = List.of("en", "fr", "es", "pt");

    @Bean
    public Map<String, Properties> keywordsByLanguage() throws IOException {
        Map<String, Properties> map = new HashMap<>();
        for (String lang : LANGUAGES) {
            Properties props = new Properties();
            ClassPathResource res = new ClassPathResource("nlp/" + lang + "/keywords.properties");
            props.load(new InputStreamReader(res.getInputStream(), "UTF-8"));
            map.put(lang, props);
        }
        return map;
    }

    @Bean
    public Map<String, Dictionary> sharedDictionaries() throws IOException {
        Map<String, Dictionary> map = new HashMap<>();
        map.put("VEHICLE_MAKE", loadDictionary("nlp/shared/makes.txt"));
        map.put("VEHICLE_MODEL", loadDictionary("nlp/shared/models.txt"));
        return map;
    }

    @Bean
    public Map<String, Map<String, Dictionary>> langDictionaries() throws IOException {
        Map<String, Map<String, Dictionary>> outer = new HashMap<>();
        for (String lang : LANGUAGES) {
            Map<String, Dictionary> inner = new HashMap<>();
            inner.put("COLOR", loadDictionary("nlp/" + lang + "/colors.txt"));
            inner.put("BODY_TYPE", loadDictionary("nlp/" + lang + "/body-types.txt"));
            outer.put(lang, inner);
        }
        return outer;
    }

    private Dictionary loadDictionary(String classpathResource) throws IOException {
        Dictionary dict = new Dictionary(false); // false = case-insensitive
        ClassPathResource res = new ClassPathResource(classpathResource);
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(res.getInputStream(), "UTF-8"))) {
            reader.lines()
                .map(String::trim)
                .filter(line -> !line.isBlank() && !line.startsWith("#"))
                .forEach(line -> dict.put(new StringList(line.split("\\s+"))));
        }
        return dict;
    }
}
