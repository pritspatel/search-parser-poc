package com.example.searchparser.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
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
    private double confidence;
}
