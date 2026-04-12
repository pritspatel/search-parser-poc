package com.example.searchparser.model;

import java.util.Objects;

public class AttributeRange {
    private Integer min;
    private Integer max;

    public AttributeRange() {}

    public AttributeRange(Integer min, Integer max) {
        this.min = min;
        this.max = max;
    }

    public Integer getMin() { return min; }
    public void setMin(Integer min) { this.min = min; }
    public Integer getMax() { return max; }
    public void setMax(Integer max) { this.max = max; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AttributeRange)) return false;
        AttributeRange that = (AttributeRange) o;
        return Objects.equals(min, that.min) && Objects.equals(max, that.max);
    }

    @Override
    public int hashCode() {
        return Objects.hash(min, max);
    }

    @Override
    public String toString() {
        return "AttributeRange(min=" + min + ", max=" + max + ")";
    }
}
