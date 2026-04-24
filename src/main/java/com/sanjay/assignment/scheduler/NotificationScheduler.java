package com.sanjay.assignment.scheduler;

import com.sanjay.assignment.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotificationScheduler {

    @Autowired
    private NotificationService notificationService;

    // Runs every 5 minutes
    @Scheduled(fixedRate = 300000)
    public void processNotifications() {

        System.out.println("Running Notification Sweeper...");

        // Example users (you can improve later)
        for (long userId = 1; userId <= 5; userId++) {

            List<Object> messages =
                    notificationService.getAndClearNotifications(userId);

            if (messages != null && !messages.isEmpty()) {

                System.out.println(
                        "Summarized Notification: " +
                                messages.get(0) +
                                " and " + (messages.size() - 1) +
                                " others interacted with your posts."
                );
            }
        }
    }
}