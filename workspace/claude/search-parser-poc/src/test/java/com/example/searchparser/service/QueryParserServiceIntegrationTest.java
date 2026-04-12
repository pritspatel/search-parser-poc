package com.example.searchparser.service;

import com.example.searchparser.model.ParseRequest;
import com.example.searchparser.model.ParseResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class QueryParserServiceIntegrationTest {

    @Autowired
    private QueryParserService service;

    private ParseRequest req(String query, String lang) {
        ParseRequest r = new ParseRequest();
        r.setQuery(query);
        r.setLanguage(lang);
        return r;
    }

    @Test
    void parse_en_redSuvUnder30kLowMileage() {
        ParseResult r = service.parse(req("red SUV under $30k with low mileage", "en"));
        assertThat(r.getExteriorBaseColor()).isEqualTo("red");
        assertThat(r.getBodyType()).isEqualTo("suv");
        assertThat(r.getPriceRange().getMax()).isEqualTo(30000);
        assertThat(r.getMileageRange().getMax()).isEqualTo(50000);
        assertThat(r.getVin()).isNull();
    }

    @Test
    void parse_en_2019ToyotaCamryAutomatic() {
        ParseResult r = service.parse(req("2019 Toyota Camry automatic", "en"));
        assertThat(r.getYearRange().getMin()).isEqualTo(2019);
        assertThat(r.getYearRange().getMax()).isEqualTo(2019);
        assertThat(r.getMake()).isEqualTo("toyota");
        assertThat(r.getModel()).isEqualTo("camry");
        assertThat(r.getTransmission()).isEqualTo("automatic");
    }

    @Test
    void parse_en_vin() {
        ParseResult r = service.parse(req("1HGCM82633A004352 red sedan", "en"));
        assertThat(r.getVin()).isEqualTo("1HGCM82633A004352");
        assertThat(r.getExteriorBaseColor()).isEqualTo("red");
        assertThat(r.getBodyType()).isEqualTo("sedan");
    }

    @Test
    void parse_fr_suvRougeSous30000() {
        ParseResult r = service.parse(req("SUV rouge sous 30 000€ faible kilométrage", "fr"));
        assertThat(r.getBodyType()).isEqualTo("suv");
        assertThat(r.getExteriorBaseColor()).isEqualTo("rouge");
        assertThat(r.getPriceRange().getMax()).isEqualTo(30000);
        assertThat(r.getMileageRange().getMax()).isEqualTo(50000);
    }

    @Test
    void parse_es_sedanAzulAutomatico() {
        ParseResult r = service.parse(req("sedán azul automático menos de 25000", "es"));
        assertThat(r.getBodyType()).isEqualTo("sedán");
        assertThat(r.getExteriorBaseColor()).isEqualTo("azul");
        assertThat(r.getPriceRange().getMax()).isEqualTo(25000);
    }

    @Test
    void parse_pt_suvPreto() {
        ParseResult r = service.parse(req("SUV preto abaixo de 40000 baixa quilometragem", "pt"));
        assertThat(r.getBodyType()).isEqualTo("suv");
        assertThat(r.getExteriorBaseColor()).isEqualTo("preto");
        assertThat(r.getPriceRange().getMax()).isEqualTo(40000);
        assertThat(r.getMileageRange().getMax()).isEqualTo(50000);
    }

    @Test
    void parse_interiorColorDisambiguation() {
        ParseResult r = service.parse(req("red exterior black interior SUV", "en"));
        assertThat(r.getExteriorBaseColor()).isEqualTo("red");
        assertThat(r.getInteriorBaseColor()).isEqualTo("black");
    }

    @Test
    void parse_confidence_isPositive() {
        ParseResult r = service.parse(req("red SUV under $30k", "en"));
        assertThat(r.getConfidence()).isGreaterThan(0.0);
    }
}
