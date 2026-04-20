package com.example.pgsearch.service;

import java.util.List;

public record CatalogEntry(
        String make,
        String model,
        String bodyStyle,
        List<String> trims,
        List<String> fuelTypes,
        List<String> drivetrains,
        List<String> transmissions,
        int seating,
        int doors,
        int msrpMin,
        int msrpMax
) {}
