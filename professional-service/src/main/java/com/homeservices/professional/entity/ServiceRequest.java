package com.homeservices.professional.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ServiceRequest {
    private Integer id;
    private Integer customerId;
    private String serviceCategory;
    private BigDecimal requiredPrice;
    private LocalDate requiredDate;
    private String status;
    private LocalDateTime createdAt;

    public ServiceRequest(Integer id, Integer customerId, String serviceCategory, BigDecimal requiredPrice,
            LocalDate requiredDate, String status, LocalDateTime createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.serviceCategory = serviceCategory;
        this.requiredPrice = requiredPrice;
        this.requiredDate = requiredDate;
        this.status = status;
        this.createdAt = createdAt;
    }

    public ServiceRequest() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public String getServiceCategory() {
        return serviceCategory;
    }

    public void setServiceCategory(String serviceCategory) {
        this.serviceCategory = serviceCategory;
    }

    public BigDecimal getRequiredPrice() {
        return requiredPrice;
    }

    public void setRequiredPrice(BigDecimal requiredPrice) {
        this.requiredPrice = requiredPrice;
    }

    public LocalDate getRequiredDate() {
        return requiredDate;
    }

    public void setRequiredDate(LocalDate requiredDate) {
        this.requiredDate = requiredDate;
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
