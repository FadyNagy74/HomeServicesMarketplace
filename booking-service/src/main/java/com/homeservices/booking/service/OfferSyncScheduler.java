package com.homeservices.booking.service;

import com.homeservices.booking.Repository.BookingRepository;
import com.homeservices.booking.entity.Booking;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class OfferSyncScheduler {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ProfessionalServiceClient professionalClient;

    
    @Scheduled(fixedRate = 3000) 
    public void syncOfferStatuses() {
        List<Booking> activeOrDoneBookings = bookingRepository.findByStatusIn(List.of("CONFIRMED", "COMPLETED"));
        
        for (Booking booking : activeOrDoneBookings) {
            if (booking.getOfferId() != null) {
                professionalClient.updateOfferStatus(booking.getOfferId(), "BOOKED");
            }
        }
    }
}