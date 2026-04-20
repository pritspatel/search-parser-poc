package com.example.pgsearch.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "vehicle_options")
public class VehicleOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "option_id")
    private Long id;

    @Column(nullable = false, unique = true) private String code;
    @Column(nullable = false) private String name;
    @Column(name = "consumer_friendly_description") private String consumerFriendlyDescription;
    private String category;

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getConsumerFriendlyDescription() { return consumerFriendlyDescription; }
    public String getCategory() { return category; }
}
