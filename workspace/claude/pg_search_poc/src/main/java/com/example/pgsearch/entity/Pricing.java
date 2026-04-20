package com.example.pgsearch.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "pricing")
public class Pricing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pricing_id")
    private Long id;

    @Column(name = "vehicle_id", nullable = false)
    private Long vehicleId;

    @Column(name = "net_price", nullable = false)
    private BigDecimal netPrice;

    @Column(name = "std_price")
    private BigDecimal stdPrice;

    private BigDecimal msrp;

    @Column(name = "invoice_price")
    private BigDecimal invoicePrice;

    // effective DATERANGE, option_prices/incentives JSONB — not mapped; managed via native SQL.

    public Long getId() { return id; }
    public Long getVehicleId() { return vehicleId; }
    public BigDecimal getNetPrice() { return netPrice; }
    public BigDecimal getStdPrice() { return stdPrice; }
    public BigDecimal getMsrp() { return msrp; }
    public BigDecimal getInvoicePrice() { return invoicePrice; }
}
