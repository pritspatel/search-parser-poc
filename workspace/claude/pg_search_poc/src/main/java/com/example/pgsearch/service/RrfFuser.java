package com.example.pgsearch.service;

import com.example.pgsearch.dto.SearchMode;
import com.example.pgsearch.dto.VehicleHit;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reciprocal Rank Fusion.
 *
 * <p>Score for document d across ranked lists L_i with weights w_i:
 * RRF(d) = Σ_i  w_i * 1 / (k + rank_i(d))
 *
 * <p>rank is 1-indexed. k=60 is the standard default (Cormack 2009).
 * Higher weight amplifies a mode's contribution.
 */
@Component
public class RrfFuser {

    /**
     * @param rankedLists ordered candidate lists; index 0 = keyword, 1 = semantic
     * @param weights     per-mode weight multiplier (default 0.5/0.5)
     * @param k           number of results to return
     * @param rrfK        RRF constant (60 is standard)
     */
    public List<VehicleHit> fuse(
            List<List<VehicleHit>> rankedLists,
            Map<SearchMode, Double> weights,
            int k,
            int rrfK) {

        // Accumulate RRF scores keyed by vehicle_id.
        Map<Long, Double> rrfScores = new HashMap<>();
        // Preserve one representative VehicleHit per id (from whichever list saw it first).
        Map<Long, VehicleHit> hitById = new HashMap<>();
        // Per-mode raw scores for diagnostic perModeScore field.
        Map<Long, Map<String, Double>> perMode = new HashMap<>();

        SearchMode[] modes = {SearchMode.KEYWORD, SearchMode.SEMANTIC};

        for (int li = 0; li < rankedLists.size(); li++) {
            List<VehicleHit> list = rankedLists.get(li);
            SearchMode mode = (li < modes.length) ? modes[li] : SearchMode.KEYWORD;
            double weight = weights.getOrDefault(mode, 1.0);
            String modeKey = mode.name().toLowerCase();

            for (int rank = 0; rank < list.size(); rank++) {
                VehicleHit hit = list.get(rank);
                long id = hit.getId();
                // 1-indexed rank in the formula.
                double contribution = weight * (1.0 / (rrfK + rank + 1));
                rrfScores.merge(id, contribution, Double::sum);
                hitById.putIfAbsent(id, hit);
                perMode.computeIfAbsent(id, ignored -> new HashMap<>())
                       .put(modeKey, hit.getScore());
            }
        }

        // Sort descending by RRF score, take top k.
        List<Map.Entry<Long, Double>> sorted = new ArrayList<>(rrfScores.entrySet());
        sorted.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        List<VehicleHit> result = new ArrayList<>(Math.min(k, sorted.size()));
        for (int i = 0; i < Math.min(k, sorted.size()); i++) {
            Map.Entry<Long, Double> entry = sorted.get(i);
            long id = entry.getKey();
            // Create a copy to avoid mutating the cached hit.
            VehicleHit h = copy(hitById.get(id));
            h.setScore(entry.getValue());
            h.setPerModeScore(perMode.getOrDefault(id, Map.of()));
            result.add(h);
        }
        return result;
    }

    /** Shallow copy so we don't mutate the original list entries. */
    private static VehicleHit copy(VehicleHit src) {
        VehicleHit h = new VehicleHit();
        h.setId(src.getId());
        h.setVin(src.getVin());
        h.setMake(src.getMake());
        h.setModel(src.getModel());
        h.setTrim(src.getTrim());
        h.setYear(src.getYear());
        h.setBodyStyle(src.getBodyStyle());
        h.setExteriorColor(src.getExteriorColor());
        h.setFuelType(src.getFuelType());
        h.setDrivetrain(src.getDrivetrain());
        h.setMileage(src.getMileage());
        h.setVehicleType(src.getVehicleType());
        h.setNetPrice(src.getNetPrice());
        return h;
    }
}
