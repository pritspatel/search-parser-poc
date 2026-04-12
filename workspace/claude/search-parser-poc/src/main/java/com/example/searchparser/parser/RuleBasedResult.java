package com.example.searchparser.parser;

import com.example.searchparser.model.AttributeRange;

public record RuleBasedResult(
    AttributeRange priceRange,
    AttributeRange yearRange,
    AttributeRange mileageRange,
    String fuelType,
    String transmission
) {}
