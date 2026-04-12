package com.example.searchparser.parser;

import opennlp.tools.dictionary.Dictionary;
import opennlp.tools.util.StringList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class OpenNLPEntityExtractorTest {

    private OpenNLPEntityExtractor extractor;

    @BeforeEach
    void setUp() {
        Dictionary makeDict = new Dictionary(false);  // false = case-insensitive
        makeDict.put(new StringList("toyota"));
        makeDict.put(new StringList("ford"));
        makeDict.put(new StringList("honda"));
        makeDict.put(new StringList("land", "rover"));

        Dictionary modelDict = new Dictionary(false);
        modelDict.put(new StringList("camry"));
        modelDict.put(new StringList("f-150"));
        modelDict.put(new StringList("civic"));

        Dictionary enColorDict = new Dictionary(false);
        enColorDict.put(new StringList("red"));
        enColorDict.put(new StringList("blue"));
        enColorDict.put(new StringList("black"));
        enColorDict.put(new StringList("white"));

        Dictionary frColorDict = new Dictionary(false);
        frColorDict.put(new StringList("rouge"));
        frColorDict.put(new StringList("noir"));

        Dictionary enBodyDict = new Dictionary(false);
        enBodyDict.put(new StringList("suv"));
        enBodyDict.put(new StringList("sedan"));
        enBodyDict.put(new StringList("hatchback"));

        Dictionary frBodyDict = new Dictionary(false);
        frBodyDict.put(new StringList("suv"));
        frBodyDict.put(new StringList("berline"));

        Map<String, Dictionary> shared = Map.of("makes", makeDict, "models", modelDict);
        Map<String, Map<String, Dictionary>> lang = Map.of(
            "en", Map.of("colors", enColorDict, "body-types", enBodyDict),
            "fr", Map.of("colors", frColorDict, "body-types", frBodyDict)
        );

        extractor = new OpenNLPEntityExtractor(shared, lang);
    }

    @Test
    void extractMake_toyota() {
        NerResult r = extractor.extract("toyota camry under 30000", "en");
        assertThat(r.make()).isEqualTo("toyota");
    }

    @Test
    void extractModel_camry() {
        NerResult r = extractor.extract("toyota camry 2019", "en");
        assertThat(r.model()).isEqualTo("camry");
    }

    @Test
    void extractMake_multiWord_landRover() {
        NerResult r = extractor.extract("land rover suv under 50000", "en");
        assertThat(r.make()).isEqualTo("land rover");
    }

    @Test
    void extractModel_hyphenated_f150() {
        NerResult r = extractor.extract("ford f-150 automatic", "en");
        assertThat(r.model()).isEqualTo("f-150");
    }

    @Test
    void extractColor_singleColor_en() {
        NerResult r = extractor.extract("red suv under 30000", "en");
        assertThat(r.rawColors()).containsExactly("red");
    }

    @Test
    void extractColor_twoColors_en() {
        NerResult r = extractor.extract("red suv with black interior", "en");
        assertThat(r.rawColors()).containsExactly("red", "black");
    }

    @Test
    void extractColor_french_rouge() {
        NerResult r = extractor.extract("suv rouge sous 30000", "fr");
        assertThat(r.rawColors()).containsExactly("rouge");
    }

    @Test
    void extractBodyType_suv_en() {
        NerResult r = extractor.extract("red suv under 30000", "en");
        assertThat(r.bodyType()).isEqualTo("suv");
    }

    @Test
    void extractBodyType_sedan_en() {
        NerResult r = extractor.extract("2019 honda civic sedan", "en");
        assertThat(r.bodyType()).isEqualTo("sedan");
    }

    @Test
    void extractBodyType_french_berline() {
        NerResult r = extractor.extract("berline automatique sous 25000", "fr");
        assertThat(r.bodyType()).isEqualTo("berline");
    }

    @Test
    void noEntities_returnsNulls() {
        NerResult r = extractor.extract("under 30000 automatic", "en");
        assertThat(r.make()).isNull();
        assertThat(r.model()).isNull();
        assertThat(r.rawColors()).isEmpty();
        assertThat(r.bodyType()).isNull();
    }

    @Test
    void unknownLanguage_fallsBackToEn() {
        NerResult r = extractor.extract("red suv", "xx");
        assertThat(r.rawColors()).containsExactly("red");
        assertThat(r.bodyType()).isEqualTo("suv");
    }
}
