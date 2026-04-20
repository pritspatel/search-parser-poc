package com.example.pgsearch.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "vehicle_media")
public class VehicleMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "media_id")
    private Long id;

    @Column(name = "vehicle_id", nullable = false)
    private Long vehicleId;

    @Column(name = "image_type", nullable = false)
    private String imageType;

    @Column(nullable = false)
    private String url;

    @Column(name = "sequence_number", nullable = false)
    private Short sequenceNumber;

    @Column(name = "alt_text")
    private String altText;

    public Long getId() { return id; }
    public Long getVehicleId() { return vehicleId; }
    public String getImageType() { return imageType; }
    public String getUrl() { return url; }
    public Short getSequenceNumber() { return sequenceNumber; }
    public String getAltText() { return altText; }
}
