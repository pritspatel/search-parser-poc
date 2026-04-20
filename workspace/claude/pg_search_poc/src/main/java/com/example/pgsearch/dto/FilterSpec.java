package com.example.pgsearch.dto;

import java.math.BigDecimal;
import java.util.List;

public class FilterSpec {
    private String make;
    private String model;
    private Integer yearMin;
    private Integer yearMax;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private Integer mileageMax;
    private List<String> vehicleTypes;
    private Long dealerId;

    public String getMake() { return make; }
    public void setMake(String make) { this.make = make; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public Integer getYearMin() { return yearMin; }
    public void setYearMin(Integer yearMin) { this.yearMin = yearMin; }
    public Integer getYearMax() { return yearMax; }
    public void setYearMax(Integer yearMax) { this.yearMax = yearMax; }
    public BigDecimal getPriceMin() { return priceMin; }
    public void setPriceMin(BigDecimal priceMin) { this.priceMin = priceMin; }
    public BigDecimal getPriceMax() { return priceMax; }
    public void setPriceMax(BigDecimal priceMax) { this.priceMax = priceMax; }
    public Integer getMileageMax() { return mileageMax; }
    public void setMileageMax(Integer mileageMax) { this.mileageMax = mileageMax; }
    public List<String> getVehicleTypes() { return vehicleTypes; }
    public void setVehicleTypes(List<String> vehicleTypes) { this.vehicleTypes = vehicleTypes; }
    public Long getDealerId() { return dealerId; }
    public void setDealerId(Long dealerId) { this.dealerId = dealerId; }
}
