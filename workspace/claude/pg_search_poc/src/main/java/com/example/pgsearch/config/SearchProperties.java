package com.example.pgsearch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pgsearch.search")
public class SearchProperties {

    private int defaultK = 20;
    private Hybrid hybrid = new Hybrid();

    public int getDefaultK() { return defaultK; }
    public void setDefaultK(int defaultK) { this.defaultK = defaultK; }
    public Hybrid getHybrid() { return hybrid; }
    public void setHybrid(Hybrid hybrid) { this.hybrid = hybrid; }

    public static class Hybrid {
        private int rrfK = 60;
        private int candidateMultiplier = 3;
        private DefaultWeights defaultWeights = new DefaultWeights();

        public int getRrfK() { return rrfK; }
        public void setRrfK(int rrfK) { this.rrfK = rrfK; }
        public int getCandidateMultiplier() { return candidateMultiplier; }
        public void setCandidateMultiplier(int candidateMultiplier) { this.candidateMultiplier = candidateMultiplier; }
        public DefaultWeights getDefaultWeights() { return defaultWeights; }
        public void setDefaultWeights(DefaultWeights defaultWeights) { this.defaultWeights = defaultWeights; }
    }

    public static class DefaultWeights {
        private double keyword = 0.5;
        private double semantic = 0.5;

        public double getKeyword() { return keyword; }
        public void setKeyword(double keyword) { this.keyword = keyword; }
        public double getSemantic() { return semantic; }
        public void setSemantic(double semantic) { this.semantic = semantic; }
    }
}
