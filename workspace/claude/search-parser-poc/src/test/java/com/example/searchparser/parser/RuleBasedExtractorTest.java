package com.example.searchparser.parser;

import com.example.searchparser.model.AttributeRange;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

class RuleBasedExtractorTest {

    private RuleBasedExtractor extractor;

    @BeforeEach
    void setUp() {
        Properties en = new Properties();
        en.setProperty("price.under", "under|less than|below|no more than|max");
        en.setProperty("price.over", "over|more than|above|at least|min");
        en.setProperty("price.between", "between");
        en.setProperty("price.and", "and");
        en.setProperty("price.around", "around|approximately|about|roughly");
        en.setProperty("mileage.low", "low mileage|low km");
        en.setProperty("mileage.high", "high mileage|high km");
        en.setProperty("mileage.unit", "miles|km|kilometers|kilometres|mi");
        en.setProperty("year.newer", "newer than|after|since|from");
        en.setProperty("year.before", "before|older than|prior to|up to|until");
        en.setProperty("fuel.electric", "electric");
        en.setProperty("fuel.hybrid", "hybrid");
        en.setProperty("fuel.diesel", "diesel");
        en.setProperty("fuel.petrol", "petrol|gas|gasoline");
        en.setProperty("transmission.automatic", "automatic|auto");
        en.setProperty("transmission.manual", "manual|stick shift|standard");

        Properties fr = new Properties();
        fr.setProperty("price.under", "sous|moins de|en dessous de");
        fr.setProperty("price.over", "plus de|au-dessus de");
        fr.setProperty("price.between", "entre");
        fr.setProperty("price.and", "et");
        fr.setProperty("price.around", "environ|autour de");
        fr.setProperty("mileage.low", "faible kilométrage|faible km");
        fr.setProperty("mileage.high", "kilométrage élevé");
        fr.setProperty("mileage.unit", "km|kilomètres");
        fr.setProperty("year.newer", "après|depuis|à partir de");
        fr.setProperty("year.before", "avant|plus ancien que");
        fr.setProperty("fuel.electric", "électrique");
        fr.setProperty("fuel.hybrid", "hybride");
        fr.setProperty("fuel.diesel", "diesel");
        fr.setProperty("fuel.petrol", "essence");
        fr.setProperty("transmission.automatic", "automatique|auto");
        fr.setProperty("transmission.manual", "manuelle");

        extractor = new RuleBasedExtractor(Map.of("en", en, "fr", fr));
    }

    // --- VIN (tested directly on extractVin — not part of RuleBasedResult) ---

    @Test
    void extractVin_validVin() {
        assertThat(extractor.extractVin("1HGCM82633A004352 red sedan"))
            .isEqualTo("1HGCM82633A004352");
    }

    @Test
    void extractVin_notPresent() {
        assertThat(extractor.extractVin("red suv under 30000")).isNull();
    }

    @Test
    void extractVin_invalidLength_notExtracted() {
        // 16 chars — not a VIN
        assertThat(extractor.extractVin("1HGCM82633A00435 red")).isNull();
    }

    // --- Price ---

    @Test
    void extractPrice_under() {
        RuleBasedResult r = extractor.extract("suv under 30000 red", "en");
        assertThat(r.priceRange()).isEqualTo(new AttributeRange(null, 30000));
    }

    @Test
    void extractPrice_between() {
        RuleBasedResult r = extractor.extract("between 20000 and 35000", "en");
        assertThat(r.priceRange()).isEqualTo(new AttributeRange(20000, 35000));
    }

    @Test
    void extractPrice_around_appliesTenPercentBand() {
        RuleBasedResult r = extractor.extract("around 25000", "en");
        assertThat(r.priceRange().getMin()).isEqualTo(22500);
        assertThat(r.priceRange().getMax()).isEqualTo(27500);
    }

    @Test
    void extractPrice_over() {
        RuleBasedResult r = extractor.extract("more than 15000", "en");
        assertThat(r.priceRange()).isEqualTo(new AttributeRange(15000, null));
    }

    @Test
    void extractPrice_french_sous() {
        RuleBasedResult r = extractor.extract("sous 30000", "fr");
        assertThat(r.priceRange()).isEqualTo(new AttributeRange(null, 30000));
    }

    // --- Year ---

    @Test
    void extractYear_singleYear() {
        RuleBasedResult r = extractor.extract("2019 toyota camry", "en");
        assertThat(r.yearRange()).isEqualTo(new AttributeRange(2019, 2019));
    }

    @Test
    void extractYear_hyphenRange() {
        RuleBasedResult r = extractor.extract("toyota 2018-2022 automatic", "en");
        assertThat(r.yearRange()).isEqualTo(new AttributeRange(2018, 2022));
    }

    @Test
    void extractYear_newerThan() {
        RuleBasedResult r = extractor.extract("newer than 2019 suv", "en");
        assertThat(r.yearRange()).isEqualTo(new AttributeRange(2019, null));
    }

    @Test
    void extractYear_before() {
        RuleBasedResult r = extractor.extract("before 2020 sedan", "en");
        assertThat(r.yearRange()).isEqualTo(new AttributeRange(null, 2020));
    }

    // --- Mileage ---

    @Test
    void extractMileage_under() {
        RuleBasedResult r = extractor.extract("under 50000 miles suv", "en");
        assertThat(r.mileageRange()).isEqualTo(new AttributeRange(null, 50000));
        assertThat(r.priceRange()).isNull(); // mileage unit prevents double-firing as price
    }

    @Test
    void extractMileage_low() {
        RuleBasedResult r = extractor.extract("red suv low mileage", "en");
        assertThat(r.mileageRange()).isEqualTo(new AttributeRange(null, 50000));
    }

    @Test
    void extractMileage_high() {
        RuleBasedResult r = extractor.extract("high mileage diesel", "en");
        assertThat(r.mileageRange()).isEqualTo(new AttributeRange(100000, null));
    }

    @Test
    void extractMileage_french_faibleKilometrage() {
        RuleBasedResult r = extractor.extract("suv faible kilométrage", "fr");
        assertThat(r.mileageRange()).isEqualTo(new AttributeRange(null, 50000));
    }

    // --- Fuel type ---

    @Test
    void extractFuel_electric() {
        RuleBasedResult r = extractor.extract("electric hatchback", "en");
        assertThat(r.fuelType()).isEqualTo("electric");
    }

    @Test
    void extractFuel_french_electrique() {
        RuleBasedResult r = extractor.extract("voiture électrique", "fr");
        assertThat(r.fuelType()).isEqualTo("électrique");
    }

    @Test
    void extractFuel_diesel() {
        RuleBasedResult r = extractor.extract("diesel truck under 20000", "en");
        assertThat(r.fuelType()).isEqualTo("diesel");
    }

    // --- Transmission ---

    @Test
    void extractTransmission_automatic() {
        RuleBasedResult r = extractor.extract("2019 toyota camry automatic", "en");
        assertThat(r.transmission()).isEqualTo("automatic");
    }

    @Test
    void extractTransmission_manual() {
        RuleBasedResult r = extractor.extract("manual sedan under 15000", "en");
        assertThat(r.transmission()).isEqualTo("manual");
    }

    @Test
    void extractTransmission_french_automatique() {
        RuleBasedResult r = extractor.extract("berline automatique", "fr");
        assertThat(r.transmission()).isEqualTo("automatique");
    }
}
