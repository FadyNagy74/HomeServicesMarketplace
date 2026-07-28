package com.homeservices.booking.service;

import com.homeservices.booking.Results.Result;
import com.homeservices.booking.entity.Booking;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.homeservices.booking.Repository.BookingRepository;
import com.homeservices.booking.rabbitmq.Sender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private Sender sender;

   public Result createBooking(Integer customerId, Integer professionalId,
                            String serviceCategory, BigDecimal price,
                            LocalDate serviceDate,Integer offerId) {
    Booking booking = new Booking();
    booking.setCustomerId(customerId);
    booking.setProfessionalId(professionalId);
    booking.setServiceCategory(serviceCategory);
    booking.setPrice(price);
    booking.setServiceDate(serviceDate);
    booking.setStatus("PENDING");
    booking.setCreatedAt(LocalDateTime.now());
    booking.setOfferId(offerId);
    bookingRepository.save(booking);

    try {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule()); 
        Map<String, Object> payload = new HashMap<>();
        payload.put("bookingId", booking.getId());
        payload.put("customerId", customerId);
        payload.put("professionalId", professionalId);
        payload.put("serviceCategory", serviceCategory);
        payload.put("price", price);
        payload.put("serviceDate", serviceDate.toString());
        payload.put("offerId",offerId);

        String msg = objectMapper.writeValueAsString(payload);
        sender.taskSend("payment.queue", msg);

    } catch (Exception e) {
        e.printStackTrace();
    }

    return new Result(true, "Booking received, awaiting payment confirmation");
}

    public List<Booking> getCustomerBookings(Integer customerId) {
        return bookingRepository.findByCustomerId(customerId);
    }

    public List<Booking> getCustomerBookings(Integer customerId,String status) {
        return bookingRepository.findByCustomerIdAndStatus(customerId, status);
    }

    public List<Booking> getProviderBookings(Integer professionalId) {
        return bookingRepository.findByProfessionalId(professionalId);
    }
     public List<Booking> getProviderBookings(Integer professionalId,String status) {
        return bookingRepository.findByProfessionalIdAndStatus(professionalId,status);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id).orElse(null);
    }

}