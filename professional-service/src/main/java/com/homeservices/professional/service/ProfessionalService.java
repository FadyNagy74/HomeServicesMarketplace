package com.homeservices.professional.service;

import com.homeservices.professional.entity.ServiceOffer;
import com.homeservices.professional.entity.ServiceRequest;
import com.homeservices.professional.rabbitmq.ISend;
import com.homeservices.professional.repository.ProfessionalRepository;
import com.homeservices.professional.DTOs.ServiceRequestDto;
import com.homeservices.professional.Results.Result;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ProfessionalService {

    private final ProfessionalRepository repo;
    private final ISend sender;

    public ProfessionalService(ProfessionalRepository repo, ISend sender) {
        this.repo = repo;
        this.sender = sender;
    }

    public Result createServiceOffer(Integer professionalId, BigDecimal price, LocalDate availableDate, String category,
            String description) {
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            return new Result(false, "Price must be greater than $0.00");
        }
        if (availableDate == null || availableDate.isBefore(LocalDate.now())) {
            return new Result(false, "Available date cannot be in the past");
        }
        if (category == null || category.trim().isEmpty()) {
            return new Result(false, "Service category is required");
        }
        if (description == null || description.trim().isEmpty()) {
            return new Result(false, "Service description is required");
        }
        if (repo.hasActiveOfferOnDate(professionalId, availableDate)) {
            return new Result(false, "You already have an active offer for this date");
        }
        if (!isValidCategory(category)) {
            return new Result(false, "Invalid category \nValid categories are: " + repo.getAllCategories());
        }
        ServiceOffer offer = new ServiceOffer(null, professionalId, price, availableDate, category, "ACTIVE",
                description);

        return repo.addServiceOffer(offer);
    }

    public List<ServiceOffer> getActiveOffers(Integer professionalId) {
        return repo.getActiveOffersByProfessional(professionalId);
    }

    public Result updateOffer(Integer offerId, Integer professionalId, BigDecimal price, LocalDate availableDate) {
        ServiceOffer existingOffer = repo.getOfferById(offerId);
        if (existingOffer == null) {
            return new Result(false, "Service offer not found.");
        }
        if (!existingOffer.getProfessionalId().equals(professionalId)) {
            return new Result(false, "You do not have permission to update this offer");
        }
        if (price != null) {
            if (price.compareTo(BigDecimal.ZERO) <= 0)
                return new Result(false, "Price must be greater than $0.00");
            existingOffer.setPrice(price);
        }

        if (availableDate != null) {
            if (availableDate.isBefore(LocalDate.now()))
                return new Result(false, "Available date cannot be in the past");
            existingOffer.setAvailableDate(availableDate);
        }
        if (repo.hasActiveOfferOnDate(professionalId, availableDate)) {
            return new Result(false, "You already have an active offer for this date");
        }
        return repo.updatePricingAndAvailability(existingOffer);
    }

    public Result browseServicesByCategory(String category) {
        if (!isValidCategory(category)) {
            return new Result(false, "Invalid category \nValid categories are: " + repo.getAllCategories());
        }
        List<ServiceOffer> offers = repo.getActiveOffersByCategory(category);
        if (offers == null || offers.isEmpty()) {
            return new Result(false, "No active offers found for this category");
        }
        return new Result(true, null, offers);
    }

    public Result addCategory(String category) {
        List<String> categories = repo.getAllCategories();
        if (categories.contains(category.toLowerCase())) {
            return new Result(false, "Category already exists");
        }
        return repo.addCategory(category);
    }

    public Result issueServiceRequest(Integer customerId, ServiceRequestDto request) {
        if (!isValidCategory(request.category)) {
            return new Result(false, "Invalid category \nValid categories are: " + repo.getAllCategories());
        }
        if (repo.hasPendingRequest(customerId, request.category.toLowerCase(), request.date)) {
            return new Result(false,
                    "You already have a pending request for a " + request.category.toLowerCase() + " on this date");
        }
        try {
            ServiceRequest serviceRequest = new ServiceRequest(null, customerId, request.category.toLowerCase(),
                    request.price, request.date, "PENDING", null);
            Result result = repo.addServiceRequest(serviceRequest);
            if (result.isSuccess()) {
                List<ServiceOffer> matchingOffers = repo.getMatchingOffers(request.category.toLowerCase(), request.date,
                        request.price);
                for (ServiceOffer offer : matchingOffers) {
                    // service providers should be notified of new customer requests matching their
                    // services.
                    // Send notifications
                    sender.taskSend("notification.queue", "{\"recipientId\": " + offer.getProfessionalId() +
                            ", \"message\": \"New service request for " + request.category.toLowerCase() +
                            " on " + request.date + " with budget $" + request.price + "\"}");
                    System.out.println(offer);
                }
                return new Result(true, "Request saved and " + matchingOffers.size() + " professionals notified");
            }
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(false, e.getMessage());
        }
    }

    public Result acceptCustomerRequest(Integer professionalId, Integer requestId) {
    try {
        ServiceRequest request = repo.getRequestById(requestId);
        if (request == null) {
            return new Result(false, "Service request not found");
        }
        if (!"PENDING".equals(request.getStatus())) {
            return new Result(false, "Service request is not pending");
        }

        ServiceOffer matchingOffer = repo.getMatchingActiveOffer(
            professionalId,
            request.getServiceCategory().toLowerCase(),
            request.getRequiredDate(),
            request.getRequiredPrice()
        );
        if (matchingOffer == null) {
            return new Result(false, "You do not have an active offer for this request");
        }

        boolean isUpdated = repo.updateRequestStatus(requestId, "ACCEPTED");
        if (!isUpdated) {
            return new Result(false, "Request taken by someone else");
        }

        String bookingJson = String.format(
            "{\"professionalId\": %d, \"serviceCategory\": \"%s\", \"price\": %s, \"serviceDate\": \"%s\", \"offerId\": %d}",
            professionalId,
            request.getServiceCategory().toLowerCase(),
            matchingOffer.getPrice().toPlainString(),
            request.getRequiredDate().toString(),
            matchingOffer.getId()
        );

        java.net.http.HttpClient httpClient = java.net.http.HttpClient.newHttpClient();
        java.net.http.HttpRequest bookingRequest = java.net.http.HttpRequest.newBuilder()
            .uri(java.net.URI.create("http://localhost:8089/bookings"))
            .header("Content-Type", "application/json")
            .header("X-User-Id", String.valueOf(request.getCustomerId()))
            .header("X-User-Roles", "ROLE_CUSTOMER")
            .POST(java.net.http.HttpRequest.BodyPublishers.ofString(bookingJson))
            .build();

        java.net.http.HttpResponse<String> bookingResponse = httpClient
            .send(bookingRequest, java.net.http.HttpResponse.BodyHandlers.ofString());

        if (bookingResponse.statusCode() != 200) {
            return new Result(false, "Failed to create booking: " + bookingResponse.body());
        }

        sender.taskSend("notification.queue", "{\"recipientId\": " + request.getCustomerId() +
                ", \"message\": \"Your service request for " + request.getServiceCategory().toLowerCase() +
                " on " + request.getRequiredDate() + " has been accepted by a professional!\"}");

        sender.taskSend("notification.queue", "{\"recipientId\": " + professionalId +
                ", \"message\": \"You have accepted a service request for " + request.getServiceCategory().toLowerCase() +
                " on " + request.getRequiredDate() + ". Please contact the customer to finalize details.\"}");

        return new Result(true, "Service request successfully accepted!");

    } catch (Exception e) {
        e.printStackTrace();
        return new Result(false, "System error: " + e.getMessage());
    }
}

    private boolean isValidCategory(String category) {
        List<String> categories = repo.getAllCategories();
        return categories.contains(category.toLowerCase());
    }

    public Result updateOfferStatus(Integer offerId, String string) {
        repo.updateStatus(string, offerId);
        return new Result(true, "offer status changed");
    }

}