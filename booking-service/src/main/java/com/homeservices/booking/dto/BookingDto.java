package com.homeservices.booking.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import com.homeservices.booking.UserInfo;
import com.homeservices.booking.entity.Booking;
import com.homeservices.booking.service.UserServiceClient;

public class BookingDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Integer customerId;
    private Integer professionalId;
    private Integer offerId;
    private String serviceCategory;
    private BigDecimal price;

    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate serviceDate;

    private String status;

    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    private String customerUsername;
    private String professionalUsername;

    public BookingDto() {}

    public BookingDto(Long id, Integer customerId, Integer professionalId, Integer offerId, String serviceCategory,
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

    public String getCustomerUsername() {
        return customerUsername;
    }

    public void setCustomerUsername(String customerUsername) {
        this.customerUsername = customerUsername;
    }

    public String getProfessionalUsername() {
        return professionalUsername;
    }

    public void setProfessionalUsername(String professionalUsername) {
        this.professionalUsername = professionalUsername;
    }

    public static BookingDto fromEntity(Booking entity, UserInfo customerInfo, UserInfo professionalInfo) {
        if (entity == null) {
            return null;
        }

        BookingDto dto = new BookingDto();
        dto.setId(entity.getId());
        dto.setCustomerId(entity.getCustomerId());
        dto.setProfessionalId(entity.getProfessionalId());
        dto.setOfferId(entity.getOfferId()); 
        dto.setServiceCategory(entity.getServiceCategory());
        dto.setPrice(entity.getPrice());
        dto.setServiceDate(entity.getServiceDate());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());

        if (customerInfo != null) {
            dto.setCustomerUsername(customerInfo.username);
        }
        if (professionalInfo != null) {
            dto.setProfessionalUsername(professionalInfo.username);
        }

        return dto;
    }

    public static List<BookingDto> fromEntity(List<Booking> entities, UserServiceClient userServiceClient) {
        if (entities == null) {
            return Collections.emptyList();
        }
        return entities.stream()
            .map(e -> {
                UserInfo customer = userServiceClient.getUserInfo(e.getCustomerId());
                UserInfo professional = userServiceClient.getUserInfo(e.getProfessionalId());
                return fromEntity(e, customer, professional);
            })
            .collect(Collectors.toList());
    }
}