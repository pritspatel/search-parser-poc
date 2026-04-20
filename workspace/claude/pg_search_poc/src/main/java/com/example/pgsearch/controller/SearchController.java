package com.example.pgsearch.controller;

import com.example.pgsearch.dto.SearchRequest;
import com.example.pgsearch.dto.SearchResponse;
import com.example.pgsearch.service.SearchService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * POST /api/v1/search
 *
 * <p>Accepts {@link SearchRequest} with:
 * <ul>
 *   <li>mode: KEYWORD | SEMANTIC | HYBRID (required)</li>
 *   <li>query: free-text string (required for KEYWORD and SEMANTIC)</li>
 *   <li>filters: structured predicates (make, model, yearMin/Max, priceMin/Max, mileageMax, vehicleTypes, dealerId)</li>
 *   <li>weights: keyword/semantic weights for HYBRID mode (defaults to 0.5/0.5)</li>
 *   <li>k: number of results (default 20)</li>
 * </ul>
 *
 * <p>Returns {@link SearchResponse} with hits, total, tookMs, mode.
 */
@RestController
@RequestMapping("/api/v1")
public class SearchController {

    private static final Logger log = LoggerFactory.getLogger(SearchController.class);

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @PostMapping("/search")
    public ResponseEntity<SearchResponse> search(@Valid @RequestBody SearchRequest request) {
        log.debug("search mode={} query='{}' k={}", request.getMode(), request.getQuery(), request.getK());

        SearchResponse response = switch (request.getMode()) {
            case KEYWORD  -> searchService.keyword(request);
            case SEMANTIC -> searchService.semantic(request);
            case HYBRID   -> searchService.hybrid(request);
        };

        log.debug("search mode={} hits={} tookMs={}", response.getMode(), response.getTotal(), response.getTookMs());
        return ResponseEntity.ok(response);
    }
}
