package com.homeservices.notification.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.homeservices.notification.Results.Result;
import com.homeservices.notification.repository.NotificationRepository;
import com.homeservices.notification.entity.Notification;

@Service
public class NotificationService {
    private final NotificationRepository repo;

    public NotificationService(NotificationRepository repo) {
        this.repo = repo;
    }

    public Result<String> saveNotification(Integer recipientId, String message) {
        if (recipientId == null || recipientId <= 0)
            return new Result<>(false, "", "Invalid recipient id");
        if (message == null)
            return new Result<>(false, "", "Message is null");

        Notification notification = new Notification();
        notification.setRecipientId(recipientId);
        notification.setMessage(message);
        repo.save(notification);
        return new Result<>(true, "", "Notification saved successfully");
    }

    public Result<List<Notification>> getAdminNotifications() {
        List<Notification> notifications = repo.findByRecipientId(0);
        return new Result<>(true, notifications, "");
    }

    public Result<List<Notification>> getNotificationsForUser(Integer recipientId) {
        if (recipientId == null || recipientId <= 0)
            return new Result<>(false, List.of(), "Invalid recipient id");

        List<Notification> notifications = repo.findByRecipientId(recipientId);
        return new Result<>(true, notifications, "");
    }

    public Result<String> saveAdminNotification(String message) {
        if (message == null)
            return new Result<>(false, "", "Message is null");

        Notification notification = new Notification();
        notification.setRecipientId(0);
        notification.setMessage(message);
        repo.save(notification);
        return new Result<>(true, "", "Notification saved successfully");
    }

}