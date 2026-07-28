package com.homeservices.professional.DTOs;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateOfferRequest {
    public BigDecimal price;
    public LocalDate availableDate;
    public String category;
    public String description;
}
