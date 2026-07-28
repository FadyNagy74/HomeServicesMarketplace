package com.homeservices.booking.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class BookingRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer professionalId;
    private Integer offerId;
    private String serviceCategory;
    private BigDecimal price;
    private LocalDate serviceDate;

    public BookingRequest() {}

    public Integer getProfessionalId() { return professionalId; }
    public void setProfessionalId(Integer professionalId) { this.professionalId = professionalId; }

    public Integer getOfferId() { return offerId; }
    public void setOfferId(Integer offerId) { this.offerId = offerId; }

    public String getServiceCategory() { return serviceCategory; }
    public void setServiceCategory(String serviceCategory) { this.serviceCategory = serviceCategory; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public LocalDate getServiceDate() { return serviceDate; }
    public void setServiceDate(LocalDate serviceDate) { this.serviceDate = serviceDate; }
}