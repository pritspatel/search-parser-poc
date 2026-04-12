package com.example.searchparser.model;

import java.util.Objects;

public class ParseResult {
    private String rawQuery;
    private String language;
    private String vin;
    private String make;
    private String model;
    private AttributeRange yearRange;
    private String exteriorBaseColor;
    private String interiorBaseColor;
    private AttributeRange priceRange;
    private AttributeRange mileageRange;
    private String fuelType;
    private String transmission;
    private String bodyType;
    private Double confidence;

    public ParseResult() {}

    public ParseResult(String rawQuery, String language, String vin, String make, String model,
                       AttributeRange yearRange, String exteriorBaseColor, String interiorBaseColor,
                       AttributeRange priceRange, AttributeRange mileageRange, String fuelType,
                       String transmission, String bodyType, Double confidence) {
        this.rawQuery = rawQuery;
        this.language = language;
        this.vin = vin;
        this.make = make;
        this.model = model;
        this.yearRange = yearRange;
        this.exteriorBaseColor = exteriorBaseColor;
        this.interiorBaseColor = interiorBaseColor;
        this.priceRange = priceRange;
        this.mileageRange = mileageRange;
        this.fuelType = fuelType;
        this.transmission = transmission;
        this.bodyType = bodyType;
        this.confidence = confidence;
    }

    public static ParseResultBuilder builder() {
        return new ParseResultBuilder();
    }

    public String getRawQuery() { return rawQuery; }
    public void setRawQuery(String rawQuery) { this.rawQuery = rawQuery; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getVin() { return vin; }
    public void setVin(String vin) { this.vin = vin; }

    public String getMake() { return make; }
    public void setMake(String make) { this.make = make; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public AttributeRange getYearRange() { return yearRange; }
    public void setYearRange(AttributeRange yearRange) { this.yearRange = yearRange; }

    public String getExteriorBaseColor() { return exteriorBaseColor; }
    public void setExteriorBaseColor(String exteriorBaseColor) { this.exteriorBaseColor = exteriorBaseColor; }

    public String getInteriorBaseColor() { return interiorBaseColor; }
    public void setInteriorBaseColor(String interiorBaseColor) { this.interiorBaseColor = interiorBaseColor; }

    public AttributeRange getPriceRange() { return priceRange; }
    public void setPriceRange(AttributeRange priceRange) { this.priceRange = priceRange; }

    public AttributeRange getMileageRange() { return mileageRange; }
    public void setMileageRange(AttributeRange mileageRange) { this.mileageRange = mileageRange; }

    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }

    public String getTransmission() { return transmission; }
    public void setTransmission(String transmission) { this.transmission = transmission; }

    public String getBodyType() { return bodyType; }
    public void setBodyType(String bodyType) { this.bodyType = bodyType; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ParseResult)) return false;
        ParseResult that = (ParseResult) o;
        return Objects.equals(rawQuery, that.rawQuery)
            && Objects.equals(language, that.language)
            && Objects.equals(vin, that.vin)
            && Objects.equals(make, that.make)
            && Objects.equals(model, that.model)
            && Objects.equals(yearRange, that.yearRange)
            && Objects.equals(exteriorBaseColor, that.exteriorBaseColor)
            && Objects.equals(interiorBaseColor, that.interiorBaseColor)
            && Objects.equals(priceRange, that.priceRange)
            && Objects.equals(mileageRange, that.mileageRange)
            && Objects.equals(fuelType, that.fuelType)
            && Objects.equals(transmission, that.transmission)
            && Objects.equals(bodyType, that.bodyType)
            && Objects.equals(confidence, that.confidence);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rawQuery, language, vin, make, model, yearRange,
            exteriorBaseColor, interiorBaseColor, priceRange, mileageRange,
            fuelType, transmission, bodyType, confidence);
    }

    @Override
    public String toString() {
        return "ParseResult{rawQuery='" + rawQuery + "', language='" + language + "', vin='" + vin
            + "', make='" + make + "', model='" + model + "', yearRange=" + yearRange
            + ", exteriorBaseColor='" + exteriorBaseColor + "', interiorBaseColor='" + interiorBaseColor
            + "', priceRange=" + priceRange + ", mileageRange=" + mileageRange
            + ", fuelType='" + fuelType + "', transmission='" + transmission
            + "', bodyType='" + bodyType + "', confidence=" + confidence + "}";
    }

    public static class ParseResultBuilder {
        private String rawQuery;
        private String language;
        private String vin;
        private String make;
        private String model;
        private AttributeRange yearRange;
        private String exteriorBaseColor;
        private String interiorBaseColor;
        private AttributeRange priceRange;
        private AttributeRange mileageRange;
        private String fuelType;
        private String transmission;
        private String bodyType;
        private Double confidence;

        public ParseResultBuilder rawQuery(String rawQuery) { this.rawQuery = rawQuery; return this; }
        public ParseResultBuilder language(String language) { this.language = language; return this; }
        public ParseResultBuilder vin(String vin) { this.vin = vin; return this; }
        public ParseResultBuilder make(String make) { this.make = make; return this; }
        public ParseResultBuilder model(String model) { this.model = model; return this; }
        public ParseResultBuilder yearRange(AttributeRange yearRange) { this.yearRange = yearRange; return this; }
        public ParseResultBuilder exteriorBaseColor(String exteriorBaseColor) { this.exteriorBaseColor = exteriorBaseColor; return this; }
        public ParseResultBuilder interiorBaseColor(String interiorBaseColor) { this.interiorBaseColor = interiorBaseColor; return this; }
        public ParseResultBuilder priceRange(AttributeRange priceRange) { this.priceRange = priceRange; return this; }
        public ParseResultBuilder mileageRange(AttributeRange mileageRange) { this.mileageRange = mileageRange; return this; }
        public ParseResultBuilder fuelType(String fuelType) { this.fuelType = fuelType; return this; }
        public ParseResultBuilder transmission(String transmission) { this.transmission = transmission; return this; }
        public ParseResultBuilder bodyType(String bodyType) { this.bodyType = bodyType; return this; }
        public ParseResultBuilder confidence(Double confidence) { this.confidence = confidence; return this; }

        public ParseResult build() {
            return new ParseResult(rawQuery, language, vin, make, model, yearRange,
                exteriorBaseColor, interiorBaseColor, priceRange, mileageRange,
                fuelType, transmission, bodyType, confidence);
        }
    }
}
