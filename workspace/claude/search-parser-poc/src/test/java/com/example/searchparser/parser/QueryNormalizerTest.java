package com.example.searchparser.parser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class QueryNormalizerTest {

    private QueryNormalizer normalizer;

    @BeforeEach
    void setUp() {
        normalizer = new QueryNormalizer();
    }

    @Test
    void normalize_lowercasesAndTrims() {
        assertThat(normalizer.normalize("  Red SUV  ", "en")).isEqualTo("red suv");
    }

    @Test
    void normalize_kSuffix_30k() {
        assertThat(normalizer.normalize("under 30k", "en")).isEqualTo("under 30000");
    }

    @Test
    void normalize_kSuffixUpperCase() {
        assertThat(normalizer.normalize("under $30K", "en")).isEqualTo("under 30000");
    }

    @Test
    void normalize_commaNumber() {
        assertThat(normalizer.normalize("$30,000", "en")).isEqualTo("30000");
    }

    @Test
    void normalize_europeanSpaceNumber() {
        assertThat(normalizer.normalize("30 000", "en")).isEqualTo("30000");
    }

    @Test
    void normalize_stripsDollarSign() {
        assertThat(normalizer.normalize("under $30000", "en")).isEqualTo("under 30000");
    }

    @Test
    void normalize_stripsEuroSign() {
        assertThat(normalizer.normalize("sous 30 000€", "fr")).isEqualTo("sous 30000");
    }

    @Test
    void normalize_stripsPoundSign() {
        assertThat(normalizer.normalize("under £20000", "en")).isEqualTo("under 20000");
    }

    @Test
    void normalize_decimalK() {
        assertThat(normalizer.normalize("under 2.5k", "en")).isEqualTo("under 2500");
    }

    @Test
    void normalize_vinUnchangedAsAlphanumeric() {
        // VIN should not be corrupted — no k-suffix, no currency characters
        String result = normalizer.normalize("1HGCM82633A004352 red sedan", "en");
        assertThat(result).contains("1hgcm82633a004352");
    }

    @Test
    void normalize_vinWithKCharUnchanged() {
        // VIN containing K — K_SUFFIX must not fire because c follows K (no word boundary)
        String result = normalizer.normalize("2T1BURHE0KC123456 hatchback", "en");
        assertThat(result).contains("2t1burhe0kc123456");
    }

    @Test
    void normalize_nullQuery_returnsEmpty() {
        assertThat(normalizer.normalize(null, "en")).isEqualTo("");
    }

    @Test
    void normalize_blankQuery_returnsEmpty() {
        assertThat(normalizer.normalize("   ", "en")).isEqualTo("");
    }
}
