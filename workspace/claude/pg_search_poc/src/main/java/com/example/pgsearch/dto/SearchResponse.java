package com.example.pgsearch.dto;

import java.util.List;

public class SearchResponse {
    private List<VehicleHit> hits;
    private int total;
    private long tookMs;
    private String mode;

    public SearchResponse() {}

    public SearchResponse(List<VehicleHit> hits, int total, long tookMs, String mode) {
        this.hits = hits;
        this.total = total;
        this.tookMs = tookMs;
        this.mode = mode;
    }

    public List<VehicleHit> getHits() { return hits; }
    public void setHits(List<VehicleHit> hits) { this.hits = hits; }
    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
    public long getTookMs() { return tookMs; }
    public void setTookMs(long tookMs) { this.tookMs = tookMs; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
}
