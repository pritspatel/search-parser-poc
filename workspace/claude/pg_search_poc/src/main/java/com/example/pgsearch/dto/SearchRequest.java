package com.example.pgsearch.dto;

import jakarta.validation.constraints.NotNull;

public class SearchRequest {
    @NotNull
    private SearchMode mode;
    private String query;
    private FilterSpec filters;
    private RrfWeights weights;
    private Integer k;
    private Integer page;
    private Integer size;

    public SearchMode getMode() { return mode; }
    public void setMode(SearchMode mode) { this.mode = mode; }
    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    public FilterSpec getFilters() { return filters; }
    public void setFilters(FilterSpec filters) { this.filters = filters; }
    public RrfWeights getWeights() { return weights; }
    public void setWeights(RrfWeights weights) { this.weights = weights; }
    public Integer getK() { return k; }
    public void setK(Integer k) { this.k = k; }
    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }
    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }
}
