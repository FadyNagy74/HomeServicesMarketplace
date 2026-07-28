    package com.homeservices.booking.service;

    import com.homeservices.booking.UserInfo;
    import com.homeservices.booking.Repository.BookingRepository;
    import com.homeservices.booking.entity.Booking;
    import com.homeservices.booking.rabbitmq.Receiver;
    import com.homeservices.booking.rabbitmq.Sender;
    import com.fasterxml.jackson.databind.ObjectMapper;
    import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.boot.context.event.ApplicationReadyEvent;
    import org.springframework.context.event.EventListener;
    import org.springframework.stereotype.Component;
    import org.springframework.stereotype.Service;
    import org.springframework.transaction.annotation.Transactional;
    import java.util.HashMap;
    import java.util.Map;

    @Component
    public class BookingListener {

        @Autowired
        private Receiver receiver;

        @Autowired
        private BookingStatusService bookingStatusService;

        private final ObjectMapper objectMapper = new ObjectMapper();

        @EventListener(ApplicationReadyEvent.class)
        public void listenForPaymentResults() {
            receiver.workerReceive("payment_success.queue", (consumerTag, delivery) -> {
                String msg = new String(delivery.getBody());
                Map payload = objectMapper.readValue(msg, Map.class);
                Long bookingId = ((Number) payload.get("bookingId")).longValue();
                bookingStatusService.confirmBooking(bookingId);
            });

            receiver.workerReceive("payment_failed.queue", (consumerTag, delivery) -> {
                String msg = new String(delivery.getBody());
                Map payload = objectMapper.readValue(msg, Map.class);
                Long bookingId = ((Number) payload.get("bookingId")).longValue();
                bookingStatusService.rejectBooking(bookingId);
            });
        }

        @Service
        static class BookingStatusService {

            @Autowired
            private BookingRepository bookingRepository;

            @Autowired
            private Sender sender;

            @Autowired
            private UserServiceClient userServiceClient;

            private final ObjectMapper objectMapper = new ObjectMapper()
                    .registerModule(new JavaTimeModule());

            @Transactional
            public void confirmBooking(Long bookingId) {
                Booking booking = bookingRepository.findById(bookingId).orElse(null);
                if (booking == null) return;

                booking.setStatus("CONFIRMED");
                bookingRepository.save(booking);

                UserInfo customer = userServiceClient.getUserInfo(booking.getCustomerId());
                UserInfo professional = userServiceClient.getUserInfo(booking.getProfessionalId());

                try {
                    Map<String, Object> customerPayload = new HashMap<>();
                    customerPayload.put("recipientId", booking.getCustomerId());
                    customerPayload.put("message", "Your booking #" + booking.getId() + 
                        " (Offer ID: " + booking.getOfferId() + ") is confirmed" +
                        " with professional: " + (professional != null ? professional.username : "Unknown") +
                        " for " + booking.getServiceCategory() +
                        " on " + booking.getServiceDate() +
                        " at $" + booking.getPrice());
                    sender.taskSend("notification.queue", objectMapper.writeValueAsString(customerPayload));

                    Map<String, Object> professionalPayload = new HashMap<>();
                    professionalPayload.put("recipientId", booking.getProfessionalId());
                    professionalPayload.put("message", "You have a new confirmed booking #" + booking.getId() +
                        " (Offer ID: " + booking.getOfferId() + ")" +
                        " with customer: " + (customer != null ? customer.username : "Unknown") +
                        " for " + booking.getServiceCategory() +
                        " on " + booking.getServiceDate() +
                        " at $" + booking.getPrice());
                    sender.taskSend("notification.queue", objectMapper.writeValueAsString(professionalPayload));

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Transactional
            public void rejectBooking(Long bookingId) {
                Booking booking = bookingRepository.findById(bookingId).orElse(null);
                if (booking == null) return;

                booking.setStatus("REJECTED");
                bookingRepository.save(booking);

                try {
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("recipientId", booking.getCustomerId());
                    payload.put("message", "Your booking #" + booking.getId() +
                        " (Offer ID: " + booking.getOfferId() + ")" + 
                        " for " + booking.getServiceCategory() +
                        " on " + booking.getServiceDate() +
                        " at $" + booking.getPrice() +
                        " was rejected due to insufficient balance");

                    sender.taskSend("notification.queue", objectMapper.writeValueAsString(payload));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }