package com.example.pgsearch.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "used_vehicle_certifications")
public class UsedVehicleCertification {

    @Id
    @Column(name = "vehicle_id")
    private Long vehicleId;

    @Column(nullable = false, length = 17)
    private String vin;

    @Column(nullable = false)
    private String program;

    @Column(name = "inspection_points")
    private Short inspectionPoints;

    @Column(name = "warranty_miles")
    private Integer warrantyMiles;

    @Column(name = "warranty_months")
    private Short warrantyMonths;

    @Column(name = "certification_date", nullable = false)
    private LocalDate certificationDate;

    // inspection_data / certification_details JSONB — not mapped.

    public Long getVehicleId() { return vehicleId; }
    public String getVin() { return vin; }
    public String getProgram() { return program; }
    public Short getInspectionPoints() { return inspectionPoints; }
    public Integer getWarrantyMiles() { return warrantyMiles; }
    public Short getWarrantyMonths() { return warrantyMonths; }
    public LocalDate getCertificationDate() { return certificationDate; }
}
