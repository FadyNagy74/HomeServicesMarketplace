package com.homeservices.payment.service;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.homeservices.payment.Results.Result;
import com.homeservices.payment.dto.PaymentEvent;
import com.homeservices.payment.rabbitmq.IReceive;
import com.homeservices.payment.rabbitmq.ISend;
import com.rabbitmq.client.DeliverCallback;
import jakarta.annotation.PostConstruct;

@Service
public class PaymentConsumerStarter {
    private final IReceive receiver;
    private final ObjectMapper mapper;
    private final PaymentService paymentService;
    private final ISend sender;

    public PaymentConsumerStarter(IReceive receiver, PaymentService paymentService, ISend sender) {
        this.receiver = receiver;
        this.mapper = new ObjectMapper();
        this.paymentService = paymentService;
        this.sender = sender;
    }

    @PostConstruct
    public void init() {
        DeliverCallback callback = (consumerTag, delivery) -> {
            String json = new String(delivery.getBody());
            System.out.println("Received: " + json);
            // handle payment event
            PaymentEvent event = mapper.readValue(json, PaymentEvent.class);
            Result res = paymentService.userPayAmount(event.getCustomerId(), event.getPrice());
            String message;
            // add bookingId to your message
            if (!res.isSuccess()) {
                message = "{\"recipientId\": " + event.getCustomerId() +
                        ", \"bookingId\": " + event.getBookingId() +
                        ", \"message\": \"Payment failed: " + res.getMessage() + "\"}";
                if (!res.isSuccess()) {
                    sender.taskSend("admin.notification.queue", message);
                    sender.taskSend("payment_failed.queue", message);
                }
            } else {
                message = "{\"recipientId\": " + event.getCustomerId() +
                        ", \"bookingId\": " + event.getBookingId() +
                        ", \"message\": \"Payment successful!\"}";
                sender.taskSend("payment_success.queue", message);
            }
        };
        receiver.workerReceive("payment.queue", callback);
    }
}
