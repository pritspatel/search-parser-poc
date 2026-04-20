package com.example.pgsearch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pgsearch.embedding")
public class EmbeddingProperties {
    private String modelId = "sentence-transformers/all-MiniLM-L6-v2";
    private int dim = 384;
    private int batchSize = 64;

    public String getModelId() { return modelId; }
    public void setModelId(String modelId) { this.modelId = modelId; }
    public int getDim() { return dim; }
    public void setDim(int dim) { this.dim = dim; }
    public int getBatchSize() { return batchSize; }
    public void setBatchSize(int batchSize) { this.batchSize = batchSize; }
}
