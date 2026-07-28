package com.homeservices.professional.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ServiceOffer {
    private Integer id;
    private Integer professionalId;
    private BigDecimal price;
    private LocalDate availableDate;
    private String category;
    private String status;
    private String description;

    public ServiceOffer() {
    }

    public ServiceOffer(Integer id, Integer professionalId, BigDecimal price, LocalDate availableDate, String category,
            String status, String description) {
        this.id = id;
        this.professionalId = professionalId;
        this.price = price;
        this.availableDate = availableDate;
        this.category = category;
        this.status = status;
        this.description = description;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getProfessionalId() {
        return professionalId;
    }

    public void setProfessionalId(Integer professionalId) {
        this.professionalId = professionalId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public LocalDate getAvailableDate() {
        return availableDate;
    }

    public void setAvailableDate(LocalDate availableDate) {
        this.availableDate = availableDate;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
