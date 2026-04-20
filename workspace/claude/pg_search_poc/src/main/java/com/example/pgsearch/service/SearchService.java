package com.example.pgsearch.service;

import com.example.pgsearch.config.SearchProperties;
import com.example.pgsearch.dto.*;
import com.example.pgsearch.repository.SearchRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Orchestrates keyword, semantic, and hybrid vehicle search.
 *
 * <p>Hybrid mode runs keyword + semantic candidate queries (each at k * candidateMultiplier)
 * then fuses via Reciprocal Rank Fusion in the application layer.
 * Structured filters come from {@link FilterSpec} in the request body; free text is fed
 * to the BM25 index and the embedding model independently.
 */
@Service
public class SearchService {

    private final SearchRepository searchRepo;
    private final EmbeddingService embeddingService;
    private final RrfFuser rrfFuser;
    private final SearchProperties props;

    public SearchService(SearchRepository searchRepo,
                         EmbeddingService embeddingService,
                         RrfFuser rrfFuser,
                         SearchProperties props) {
        this.searchRepo = searchRepo;
        this.embeddingService = embeddingService;
        this.rrfFuser = rrfFuser;
        this.props = props;
    }

    // -----------------------------------------------------------------------
    // Keyword
    // -----------------------------------------------------------------------

    public SearchResponse keyword(SearchRequest req) {
        long start = System.currentTimeMillis();
        int k = resolveK(req);
        FilterSpec filters = resolveFilters(req);

        List<VehicleHit> hits = searchRepo.searchKeyword(
                nullToEmpty(req.getQuery()), filters, k);

        return response(hits, "KEYWORD", start);
    }

    // -----------------------------------------------------------------------
    // Semantic
    // -----------------------------------------------------------------------

    public SearchResponse semantic(SearchRequest req) {
        long start = System.currentTimeMillis();
        int k = resolveK(req);
        FilterSpec filters = resolveFilters(req);

        float[] qvec = embeddingService.embed(nullToEmpty(req.getQuery()));
        List<VehicleHit> hits = searchRepo.searchSemantic(qvec, filters, k);

        return response(hits, "SEMANTIC", start);
    }

    // -----------------------------------------------------------------------
    // Hybrid (RRF)
    // -----------------------------------------------------------------------

    public SearchResponse hybrid(SearchRequest req) {
        long start = System.currentTimeMillis();
        int k = resolveK(req);
        FilterSpec filters = resolveFilters(req);
        int candidateK = k * props.getHybrid().getCandidateMultiplier();

        // Compute embedding once; reuse for semantic candidates.
        float[] qvec = embeddingService.embed(nullToEmpty(req.getQuery()));

        List<VehicleHit> kwHits  = searchRepo.searchKeyword(nullToEmpty(req.getQuery()), filters, candidateK);
        List<VehicleHit> semHits = searchRepo.searchSemantic(qvec, filters, candidateK);

        RrfWeights rw = req.getWeights();
        double kwWeight  = (rw != null && rw.getKeyword()  != null) ? rw.getKeyword()  : props.getHybrid().getDefaultWeights().getKeyword();
        double semWeight = (rw != null && rw.getSemantic() != null) ? rw.getSemantic() : props.getHybrid().getDefaultWeights().getSemantic();

        List<VehicleHit> fused = rrfFuser.fuse(
                List.of(kwHits, semHits),
                Map.of(SearchMode.KEYWORD, kwWeight, SearchMode.SEMANTIC, semWeight),
                k,
                props.getHybrid().getRrfK());

        return response(fused, "HYBRID", start);
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private int resolveK(SearchRequest req) {
        return (req.getK() != null && req.getK() > 0) ? req.getK() : props.getDefaultK();
    }

    private static FilterSpec resolveFilters(SearchRequest req) {
        return req.getFilters() != null ? req.getFilters() : new FilterSpec();
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s.trim();
    }

    private static SearchResponse response(List<VehicleHit> hits, String mode, long startMs) {
        return new SearchResponse(hits, hits.size(), System.currentTimeMillis() - startMs, mode);
    }
}
