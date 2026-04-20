package com.example.pgsearch.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
public class GmCatalog {
    private final List<CatalogEntry> entries = new ArrayList<>();
    private final List<String> exteriorColors = new ArrayList<>();
    private final List<String> interiorColors = new ArrayList<>();
    private final List<String> certificationPrograms = new ArrayList<>();

    public GmCatalog(ObjectMapper mapper) throws IOException {
        try (InputStream in = new ClassPathResource("seed/gm_catalog.json").getInputStream()) {
            JsonNode root = mapper.readTree(in);
            for (JsonNode n : root.get("catalog")) {
                entries.add(new CatalogEntry(
                        n.get("make").asText(),
                        n.get("model").asText(),
                        n.get("bodyStyle").asText(),
                        toList(n.get("trims")),
                        toList(n.get("fuelTypes")),
                        toList(n.get("drivetrains")),
                        toList(n.get("transmissions")),
                        n.get("seating").asInt(),
                        n.get("doors").asInt(),
                        n.get("msrpMin").asInt(),
                        n.get("msrpMax").asInt()
                ));
            }
            root.get("exteriorColors").forEach(v -> exteriorColors.add(v.asText()));
            root.get("interiorColors").forEach(v -> interiorColors.add(v.asText()));
            root.get("certificationPrograms").forEach(v -> certificationPrograms.add(v.asText()));
        }
    }

    private static List<String> toList(JsonNode arr) {
        List<String> out = new ArrayList<>();
        arr.forEach(v -> out.add(v.asText()));
        return out;
    }

    public List<CatalogEntry> entries() { return entries; }
    public List<String> exteriorColors() { return exteriorColors; }
    public List<String> interiorColors() { return interiorColors; }
    public List<String> certificationPrograms() { return certificationPrograms; }
}
