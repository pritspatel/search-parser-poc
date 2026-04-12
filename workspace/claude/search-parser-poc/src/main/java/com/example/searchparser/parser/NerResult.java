package com.example.searchparser.parser;

import java.util.List;

public record NerResult(
    String make,
    String model,
    List<String> rawColors,   // colours in order of appearance
    String bodyType
) {}
