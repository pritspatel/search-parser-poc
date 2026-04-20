package com.example.pgsearch.dto;

public class RrfWeights {
    private Double keyword;
    private Double semantic;

    public RrfWeights() {}
    public RrfWeights(Double keyword, Double semantic) {
        this.keyword = keyword;
        this.semantic = semantic;
    }

    public Double getKeyword() { return keyword; }
    public void setKeyword(Double keyword) { this.keyword = keyword; }
    public Double getSemantic() { return semantic; }
    public void setSemantic(Double semantic) { this.semantic = semantic; }
}
