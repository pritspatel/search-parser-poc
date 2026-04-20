package com.example.pgsearch.repository;

import com.example.pgsearch.dto.FilterSpec;
import com.example.pgsearch.dto.VehicleHit;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Native SQL search using pg_textsearch (BM25) and pgvectorscale (DiskANN).
 *
 * <p>Keyword query:  ORDER BY search_document &lt;@&gt; to_bm25query(:q, 'vehicles_bm25') ASC
 *    (pg_textsearch returns negative BM25 score; lower = better match)</p>
 *
 * <p>Semantic query: ORDER BY embedding &lt;=&gt; CAST(:qvec AS vector) ASC
 *    (cosine distance; lower = more similar)</p>
 */
@Repository
public class SearchRepositoryImpl implements SearchRepository {

    private static final RowMapper<VehicleHit> HIT_MAPPER = (rs, rowNum) -> {
        VehicleHit h = new VehicleHit();
        h.setId(rs.getLong("id"));
        h.setVin(rs.getString("vin"));
        h.setMake(rs.getString("make"));
        h.setModel(rs.getString("model"));
        h.setTrim(rs.getString("trim"));
        h.setYear(rs.getInt("year"));
        h.setBodyStyle(rs.getString("body_style"));
        h.setExteriorColor(rs.getString("exterior_color"));
        h.setFuelType(rs.getString("fuel_type"));
        h.setDrivetrain(rs.getString("drivetrain"));
        h.setMileage(rs.getInt("mileage"));
        h.setVehicleType(rs.getString("vehicle_type"));
        h.setNetPrice(rs.getBigDecimal("net_price"));
        h.setScore(rs.getDouble("score"));
        return h;
    };

    private final NamedParameterJdbcTemplate jdbc;

    public SearchRepositoryImpl(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // -----------------------------------------------------------------------
    // Keyword (BM25)
    // -----------------------------------------------------------------------

    @Override
    public List<VehicleHit> searchKeyword(String query, FilterSpec filters, int k) {
        Map<String, Object> params = new HashMap<>();
        params.put("q", query);
        params.put("k", k);

        String whereClause = buildWhereClause(filters, params);

        // pg_textsearch: <@> returns float8 (negative); ORDER BY ASC puts best matches first.
        // to_bm25query(query_text, index_name) forces explicit index usage.
        String sql = """
                SELECT v.vehicle_id         AS id,
                       v.vin,
                       v.make,
                       v.model,
                       v.trim,
                       v.year::int          AS year,
                       v.body_style,
                       v.exterior_color,
                       v.fuel_type,
                       v.drivetrain,
                       v.mileage,
                       v.vehicle_type,
                       p.net_price,
                       -(v.search_document <@> to_bm25query(:q, 'vehicles_bm25')) AS score
                FROM   vehicles v
                JOIN   pricing  p ON p.vehicle_id = v.vehicle_id
                                 AND p.effective @> CURRENT_DATE
                WHERE  true
                """ + whereClause + """
                ORDER BY v.search_document <@> to_bm25query(:q, 'vehicles_bm25')
                LIMIT  :k
                """;

        return jdbc.query(sql, params, HIT_MAPPER);
    }

    // -----------------------------------------------------------------------
    // Semantic (DiskANN)
    // -----------------------------------------------------------------------

    @Override
    public List<VehicleHit> searchSemantic(float[] queryVector, FilterSpec filters, int k) {
        Map<String, Object> params = new HashMap<>();
        params.put("qvec", vectorLiteral(queryVector));
        params.put("k", k);

        String whereClause = buildWhereClause(filters, params);

        // Cosine distance <=>: lower = more similar. Score = 1 - distance (higher = more similar).
        String sql = """
                SELECT v.vehicle_id         AS id,
                       v.vin,
                       v.make,
                       v.model,
                       v.trim,
                       v.year::int          AS year,
                       v.body_style,
                       v.exterior_color,
                       v.fuel_type,
                       v.drivetrain,
                       v.mileage,
                       v.vehicle_type,
                       p.net_price,
                       1.0 - (v.embedding <=> CAST(:qvec AS vector)) AS score
                FROM   vehicles v
                JOIN   pricing  p ON p.vehicle_id = v.vehicle_id
                                 AND p.effective @> CURRENT_DATE
                WHERE  v.embedding IS NOT NULL
                """ + whereClause + """
                ORDER BY v.embedding <=> CAST(:qvec AS vector)
                LIMIT  :k
                """;

        return jdbc.query(sql, params, HIT_MAPPER);
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    /**
     * Builds an AND-joined WHERE fragment from FilterSpec.
     * All added params are stored in the mutable {@code params} map.
     * Returns empty string if no filters are set.
     */
    private String buildWhereClause(FilterSpec f, Map<String, Object> params) {
        if (f == null) return "";
        List<String> clauses = new ArrayList<>();

        if (f.getMake() != null && !f.getMake().isBlank()) {
            clauses.add("v.make ILIKE :make");
            params.put("make", f.getMake());
        }
        if (f.getModel() != null && !f.getModel().isBlank()) {
            clauses.add("v.model ILIKE :model");
            params.put("model", f.getModel());
        }
        if (f.getYearMin() != null) {
            clauses.add("v.year >= :yearMin");
            params.put("yearMin", f.getYearMin());
        }
        if (f.getYearMax() != null) {
            clauses.add("v.year <= :yearMax");
            params.put("yearMax", f.getYearMax());
        }
        if (f.getPriceMin() != null) {
            clauses.add("p.net_price >= :priceMin");
            params.put("priceMin", f.getPriceMin());
        }
        if (f.getPriceMax() != null) {
            clauses.add("p.net_price <= :priceMax");
            params.put("priceMax", f.getPriceMax());
        }
        if (f.getMileageMax() != null) {
            clauses.add("v.mileage <= :mileageMax");
            params.put("mileageMax", f.getMileageMax());
        }
        if (f.getVehicleTypes() != null && !f.getVehicleTypes().isEmpty()) {
            clauses.add("v.vehicle_type IN (:vehicleTypes)");
            params.put("vehicleTypes", f.getVehicleTypes());
        }
        if (f.getDealerId() != null) {
            clauses.add("v.dealer_id = :dealerId");
            params.put("dealerId", f.getDealerId());
        }

        return clauses.isEmpty() ? "" : " AND " + String.join(" AND ", clauses) + "\n";
    }

    /** Converts float[] to Postgres vector literal: '[0.1,0.2,...]' */
    private static String vectorLiteral(float[] v) {
        StringBuilder sb = new StringBuilder(v.length * 9 + 2);
        sb.append('[');
        for (int i = 0; i < v.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(v[i]);
        }
        sb.append(']');
        return sb.toString();
    }
}
