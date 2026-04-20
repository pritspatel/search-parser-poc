package com.example.pgsearch.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "vehicle_option_assignments")
@IdClass(VehicleOptionAssignmentId.class)
public class VehicleOptionAssignment {

    @Id
    @Column(name = "vehicle_id")
    private Long vehicleId;

    @Id
    @Column(name = "option_id")
    private Long optionId;

    public Long getVehicleId() { return vehicleId; }
    public Long getOptionId() { return optionId; }
}
