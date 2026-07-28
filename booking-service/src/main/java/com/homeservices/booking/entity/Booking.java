package com.homeservices.booking.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id")
    private Integer customerId;

    @Column(name = "professional_id")
    private Integer professionalId;

    @Column(name = "offer_id")
    private Integer offerId;

    @Column(name = "service_category")
    private String serviceCategory;

    private BigDecimal price;

    @Column(name = "service_date")
    private LocalDate serviceDate;

    private String status; 

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Booking() {}

    public Booking(Long id, Integer customerId, Integer professionalId, Integer offerId, String serviceCategory,
            BigDecimal price, LocalDate serviceDate, String status, LocalDateTime createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.professionalId = professionalId;
        this.offerId = offerId;
        this.serviceCategory = serviceCategory;
        this.price = price;
        this.serviceDate = serviceDate;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public Integer getProfessionalId() {
        return professionalId;
    }

    public void setProfessionalId(Integer professionalId) {
        this.professionalId = professionalId;
    }

    public Integer getOfferId() {
        return offerId;
    }

    public void setOfferId(Integer offerId) {
        this.offerId = offerId;
    }

    public String getServiceCategory() {
        return serviceCategory;
    }

    public void setServiceCategory(String serviceCategory) {
        this.serviceCategory = serviceCategory;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public LocalDate getServiceDate() {
        return serviceDate;
    }

    public void setServiceDate(LocalDate serviceDate) {
        this.serviceDate = serviceDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}