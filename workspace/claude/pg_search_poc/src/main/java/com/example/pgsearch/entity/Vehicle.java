package com.example.pgsearch.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vehicle_id")
    private Long id;

    @Column(nullable = false, length = 17, unique = true)
    private String vin;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false)
    private VehicleType vehicleType;

    @Column(nullable = false) private String make;
    @Column(nullable = false) private String model;
    private String trim;

    @Column(nullable = false) private Short year;

    @Column(name = "body_style")     private String bodyStyle;
    @Column(name = "exterior_color") private String exteriorColor;
    @Column(name = "interior_color") private String interiorColor;
    private String drivetrain;
    private String transmission;
    @Column(name = "fuel_type")      private String fuelType;
    private String engine;

    @Column(nullable = false) private Integer mileage;

    @Column(name = "mpg_city") private Short mpgCity;
    @Column(name = "mpg_hwy")  private Short mpgHwy;

    private Short doors;
    private Short seating;
    private Short cylinders;
    private Short horsepower;

    @Column(name = "condition_grade") private String conditionGrade;
    @Column(name = "title_status")    private String titleStatus;
    @Column(name = "accident_count")  private Short accidentCount;
    @Column(name = "previous_owners") private Short previousOwners;

    @Column(name = "dealer_id", nullable = false)
    private Long dealerId;

    private String description;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    // Intentionally NOT mapped (native SQL handles these; Hibernate ddl-auto=validate tolerates extra DB columns):
    //   search_document TEXT GENERATED ...
    //   embedding vector(384)
    //   attributes JSONB

    public Long getId() { return id; }
    public String getVin() { return vin; }
    public VehicleType getVehicleType() { return vehicleType; }
    public String getMake() { return make; }
    public String getModel() { return model; }
    public String getTrim() { return trim; }
    public Short getYear() { return year; }
    public String getBodyStyle() { return bodyStyle; }
    public String getExteriorColor() { return exteriorColor; }
    public String getInteriorColor() { return interiorColor; }
    public String getDrivetrain() { return drivetrain; }
    public String getTransmission() { return transmission; }
    public String getFuelType() { return fuelType; }
    public String getEngine() { return engine; }
    public Integer getMileage() { return mileage; }
    public Short getMpgCity() { return mpgCity; }
    public Short getMpgHwy() { return mpgHwy; }
    public Short getDoors() { return doors; }
    public Short getSeating() { return seating; }
    public Short getCylinders() { return cylinders; }
    public Short getHorsepower() { return horsepower; }
    public String getConditionGrade() { return conditionGrade; }
    public String getTitleStatus() { return titleStatus; }
    public Short getAccidentCount() { return accidentCount; }
    public Short getPreviousOwners() { return previousOwners; }
    public Long getDealerId() { return dealerId; }
    public String getDescription() { return description; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}
