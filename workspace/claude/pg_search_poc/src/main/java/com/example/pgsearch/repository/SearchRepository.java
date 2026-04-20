package com.example.pgsearch.repository;

import com.example.pgsearch.dto.FilterSpec;
import com.example.pgsearch.dto.VehicleHit;

import java.util.List;

/**
 * Native-SQL search repository for keyword (BM25) and semantic (DiskANN) modes.
 * Implementation in {@link SearchRepositoryImpl}.
 */
public interface SearchRepository {

    /**
     * BM25 keyword search using pg_textsearch. Ordered by BM25 rank (best first).
     */
    List<VehicleHit> searchKeyword(String query, FilterSpec filters, int k);

    /**
     * ANN semantic search using pgvectorscale DiskANN. Ordered by cosine distance (closest first).
     */
    List<VehicleHit> searchSemantic(float[] queryVector, FilterSpec filters, int k);
}
