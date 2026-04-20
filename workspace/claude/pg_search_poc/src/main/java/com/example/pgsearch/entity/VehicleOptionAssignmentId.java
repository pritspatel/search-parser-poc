package com.example.pgsearch.entity;

import java.io.Serializable;
import java.util.Objects;

public class VehicleOptionAssignmentId implements Serializable {
    private Long vehicleId;
    private Long optionId;

    public VehicleOptionAssignmentId() {}
    public VehicleOptionAssignmentId(Long vehicleId, Long optionId) {
        this.vehicleId = vehicleId;
        this.optionId = optionId;
    }

    public Long getVehicleId() { return vehicleId; }
    public Long getOptionId() { return optionId; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof VehicleOptionAssignmentId that)) return false;
        return Objects.equals(vehicleId, that.vehicleId) && Objects.equals(optionId, that.optionId);
    }
    @Override public int hashCode() { return Objects.hash(vehicleId, optionId); }
}
