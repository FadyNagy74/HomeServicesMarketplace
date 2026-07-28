package com.homeservices.notification.controller;

import org.springframework.web.bind.annotation.*;

import com.homeservices.notification.service.NotificationService;
import com.homeservices.notification.Results.Result;
import org.springframework.http.ResponseEntity;
import com.homeservices.notification.entity.Notification;
import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/admin")
    public ResponseEntity<?> getAdminNotifications(
            @RequestHeader(value = "X-User-Roles", required = false) String roles) {

        if (roles == null || !roles.contains("ROLE_ADMIN")) {
            return ResponseEntity.status(403)
                    .body(new Result<>(false, "", "Unauthorized: Only admins can view this"));
        }

        Result<List<Notification>> result = notificationService.getAdminNotifications();
        if (!result.isSuccess()) {
            return ResponseEntity.badRequest().body(result);
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<Result<List<Notification>>> viewNotifications(
            @RequestHeader(value = "X-User-Id", required = false) Integer userId,
            @RequestHeader(value = "X-User-Roles", required = false) String roles) {
        if (userId == null) {
            return ResponseEntity.status(403).body(
                    new Result<>(false, null, "Unauthorized only authenticated users can view notifications"));
        }
        Result<List<Notification>> result = notificationService.getNotificationsForUser(userId);
        if (roles.contains("ROLE_ADMIN")) {
            Result<List<Notification>> adminResult = notificationService.getAdminNotifications();
            if (!adminResult.isSuccess()) {
                return ResponseEntity.badRequest().body(adminResult);
            }
            List<Notification> combinedNotifications = result.getValue();
            combinedNotifications.addAll(adminResult.getValue());
            return ResponseEntity.ok(new Result<>(true, combinedNotifications, ""));
        }
        if (!result.isSuccess()) {
            return ResponseEntity.badRequest().body(result);
        }
        return ResponseEntity.ok(result);
    }

}
