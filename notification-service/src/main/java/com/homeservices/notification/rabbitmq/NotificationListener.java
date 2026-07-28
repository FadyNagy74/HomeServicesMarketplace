package com.homeservices.notification.rabbitmq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.homeservices.notification.dto.NotificationEvent;
import com.homeservices.notification.repository.NotificationRepository;
import com.homeservices.notification.service.NotificationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {

    private final NotificationService notificationService;
    private final NotificationRepository repo;
    private final ObjectMapper mapper;

    public NotificationListener(NotificationService notificationService, NotificationRepository repo) {
        this.notificationService = notificationService;
        this.repo = repo;
        this.mapper = new ObjectMapper();
    }

    @RabbitListener(queues = "admin.notification.queue")
    public void notifyAdmin(String json) {
        notificationService.saveAdminNotification("Payment failure: " + json);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void receiveMessage(String json) {
        try {
            System.out.println("Received: " + json);
            NotificationEvent event = mapper.readValue(json, NotificationEvent.class);
            notificationService.saveNotification(event.getRecipientId(), event.getMessage());
        } catch (Exception e) {
            System.err.println("Failed to process message: " + e.getMessage());
        }
    }
}