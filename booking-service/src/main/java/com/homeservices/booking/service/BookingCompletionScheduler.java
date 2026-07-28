package com.homeservices.booking.service;

import com.homeservices.booking.Repository.BookingRepository;
import com.homeservices.booking.entity.Booking;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.List;

@Component
public class BookingCompletionScheduler {

    @Autowired
    private BookingRepository bookingRepository;

    @Scheduled(fixedRate = 10000) 
    public void markCompletedBookings() {
        List<Booking> pastBookings = bookingRepository.findConfirmedPastBookings(LocalDate.now());
        for (Booking booking : pastBookings) {
            booking.setStatus("COMPLETED");
            bookingRepository.save(booking);
        }
    }
}