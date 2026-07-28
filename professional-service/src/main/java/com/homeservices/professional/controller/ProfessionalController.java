package com.homeservices.professional.controller;

import org.springframework.web.bind.annotation.*;

import com.homeservices.professional.DTOs.CreateOfferRequest;
import com.homeservices.professional.DTOs.ServiceRequestDto;
import com.homeservices.professional.DTOs.UpdateOfferRequest;
import com.homeservices.professional.service.ProfessionalService;
import com.homeservices.professional.Results.Result;
import com.homeservices.professional.entity.ServiceOffer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/professionals")
public class ProfessionalController {

    private final ProfessionalService professionalService;

    public ProfessionalController(ProfessionalService professionalService) {
        this.professionalService = professionalService;
    }

    @PostMapping("/offers")
    public ResponseEntity<String> createServiceOffer(
            @RequestHeader(value = "X-User-Id", required = false) Integer userId,
            @RequestHeader(value = "X-User-Username", required = false) String username,
            @RequestHeader(value = "X-User-Profession", required = false) String professionType,
            @RequestHeader(value = "X-User-Roles", required = false) String roles,
            @RequestBody CreateOfferRequest request) {

        if (userId == null || roles == null || !roles.contains("ROLE_PROFESSIONAL")) {
            return ResponseEntity.status(403).body("Unauthorized only service professionals can create offers");
        }
        if (request.category == null || request.category.isEmpty()) {
            return ResponseEntity.badRequest().body("Must enter category");
        }
        Result result = professionalService.createServiceOffer(
                userId,
                request.price,
                request.availableDate,
                request.category.toLowerCase(),
                request.description);
        if (result.isSuccess()) {
            return ResponseEntity.ok(result.getMessage());
        } else {
            return ResponseEntity.badRequest().body(result.getMessage());
        }
    }

    @GetMapping("/offers")
    public ResponseEntity<?> viewAllActiveOffers(
            @RequestHeader(value = "X-User-Id", required = false) Integer userId,
            @RequestHeader(value = "X-User-Username", required = false) String username,
            @RequestHeader(value = "X-User-Profession", required = false) String professionType,
            @RequestHeader(value = "X-User-Roles", required = false) String roles) {
        if (userId == null || roles == null || !roles.contains("ROLE_PROFESSIONAL")) {
            return ResponseEntity.status(403).body("Unauthorized: Only service professionals can view their offers.");
        }
        List<ServiceOffer> activeOffers = professionalService.getActiveOffers(userId);
        if (activeOffers.isEmpty()) {
            return ResponseEntity.ok("You currently have no active service offers.");
        }

        return ResponseEntity.ok(activeOffers);
    }

    @PostMapping("/offers/{id}")
    public ResponseEntity<?> updateServiceOffer(
            @PathVariable("id") Integer offerId,
            @RequestHeader(value = "X-User-Id", required = false) Integer userId,
            @RequestHeader(value = "X-User-Username", required = false) String username,
            @RequestHeader(value = "X-User-Profession", required = false) String professionType,
            @RequestHeader(value = "X-User-Roles", required = false) String roles,
            @RequestBody UpdateOfferRequest request) {
        if (userId == null || roles == null || !roles.contains("ROLE_PROFESSIONAL")) {
            return ResponseEntity.status(403)
                    .body(new Result(false, "Unauthorized only service professionals can update offers"));
        }
        if (request.price == null && request.availableDate == null) {
            return ResponseEntity.badRequest()
                    .body(new Result(false, "Price and available date cannot be null at the same time"));
        }
        Result result = professionalService.updateOffer(
                offerId,
                userId,
                request.price,
                request.availableDate);
        if (result.isSuccess()) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }
    @PostMapping("/offers/{id}/status")
public ResponseEntity<?> updateOfferStatus(
        @PathVariable("id") Integer offerId,
        @RequestBody Map<String, String> body) {

    Result result = professionalService.updateOfferStatus(offerId, body.get("status"));
    if (result.isSuccess()) {
        return ResponseEntity.ok(result);
    } else {
        return ResponseEntity.badRequest().body(result);
    }
}

    @GetMapping("/services/categories/{category}")
    public ResponseEntity<?> browseServicesByCategory(@PathVariable("category") String category,
            @RequestHeader(value = "X-User-Id", required = false) Integer userId,
            @RequestHeader(value = "X-User-Username", required = false) String username,
            @RequestHeader(value = "X-User-Profession", required = false) String professionType,
            @RequestHeader(value = "X-User-Roles", required = false) String roles) {
        if (userId == null || roles == null || !roles.contains("ROLE_CUSTOMER")) {
            return ResponseEntity.status(403)
                    .body(new Result(false, "Unauthorized only customers can browse services"));
        }
        if (category == null || category.isEmpty()) {
            return ResponseEntity.status(403).body(new Result(false, "Must enter category"));
        }

        Result result = professionalService.browseServicesByCategory(category.toLowerCase());
        if (result.isSuccess()) {
            return ResponseEntity.ok(result.getData());
        } else {
            return ResponseEntity.badRequest().body(result.getMessage());
        }

    }

    @PostMapping("/requests")
    public ResponseEntity<?> issueServiceRequest(
            @RequestHeader(value = "X-User-Id", required = false) Integer customerId,
            @RequestHeader(value = "X-User-Roles", required = false) String roles,
            @RequestBody ServiceRequestDto request) {

        if (customerId == null || roles == null || !roles.contains("ROLE_CUSTOMER")) {
            return ResponseEntity.status(403)
                    .body(new Result(false, "Unauthorized only customers can issue service requests"));
        }
        if (request == null) {
            return ResponseEntity.badRequest().body(new Result(false, "Must enter service request details"));
        }
        if (request.category == null || request.category.isEmpty()) {
            return ResponseEntity.badRequest().body(new Result(false, "Must enter category"));
        }
        if (request.date == null || request.date.isBefore(LocalDate.now())) {
            return ResponseEntity.badRequest().body(new Result(false, "Must enter valid date"));
        }
        if (request.price == null || request.price.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body(new Result(false, "Must enter valid price"));
        }
        Result result = professionalService.issueServiceRequest(customerId, request);
        if (result.isSuccess()) {
            return ResponseEntity.ok(result.getMessage());
        } else {
            return ResponseEntity.badRequest().body(result.getMessage());
        }

    }

    @PostMapping("/categories")
    public ResponseEntity<?> addServiceCategory(
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "X-User-Id", required = false) Integer userId,
            @RequestHeader(value = "X-User-Username", required = false) String username,
            @RequestHeader(value = "X-User-Profession", required = false) String professionType,
            @RequestHeader(value = "X-User-Roles", required = false) String roles) {
        if (userId == null || roles == null || !roles.contains("ROLE_ADMIN")) {
            return ResponseEntity.status(403).body(new Result(false, "Unauthorized only admins can add categories"));
        }
        String category = body.get("category");
        if (category == null || category.isEmpty()) {
            return ResponseEntity.status(403).body(new Result(false, "Must enter category"));
        }
        Result result = professionalService.addCategory(category.toLowerCase());
        if (result.isSuccess()) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }

    }

    @PostMapping("/requests/{requestId}/accept")
    public ResponseEntity<?> acceptRequest(
            @PathVariable Integer requestId,
            @RequestHeader(value = "X-User-Id", required = false) Integer professionalId,
            @RequestHeader(value = "X-User-Roles", required = false) String roles) {
        if (professionalId == null || roles == null || !roles.contains("ROLE_PROFESSIONAL")) {
            return ResponseEntity.status(403)
                    .body(new Result(false, "Unauthorized: Only professionals can accept requests"));
        }

        Result result = professionalService.acceptCustomerRequest(professionalId, requestId);

        if (result.isSuccess()) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }
}
