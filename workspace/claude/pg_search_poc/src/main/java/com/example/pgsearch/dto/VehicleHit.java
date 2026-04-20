package com.example.pgsearch.dto;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class VehicleHit {
    private long id;
    private String vin;
    private String make;
    private String model;
    private String trim;
    private Integer year;
    private String bodyStyle;
    private String exteriorColor;
    private String fuelType;
    private String drivetrain;
    private Integer mileage;
    private String vehicleType;
    private BigDecimal netPrice;
    private double score;
    private Map<String, Double> perModeScore = new HashMap<>();

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getVin() { return vin; }
    public void setVin(String vin) { this.vin = vin; }
    public String getMake() { return make; }
    public void setMake(String make) { this.make = make; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getTrim() { return trim; }
    public void setTrim(String trim) { this.trim = trim; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    public String getBodyStyle() { return bodyStyle; }
    public void setBodyStyle(String bodyStyle) { this.bodyStyle = bodyStyle; }
    public String getExteriorColor() { return exteriorColor; }
    public void setExteriorColor(String exteriorColor) { this.exteriorColor = exteriorColor; }
    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }
    public String getDrivetrain() { return drivetrain; }
    public void setDrivetrain(String drivetrain) { this.drivetrain = drivetrain; }
    public Integer getMileage() { return mileage; }
    public void setMileage(Integer mileage) { this.mileage = mileage; }
    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    public BigDecimal getNetPrice() { return netPrice; }
    public void setNetPrice(BigDecimal netPrice) { this.netPrice = netPrice; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
    public Map<String, Double> getPerModeScore() { return perModeScore; }
    public void setPerModeScore(Map<String, Double> perModeScore) { this.perModeScore = perModeScore; }
}
