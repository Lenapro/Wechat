package com.quest.etna.config;

import com.quest.etna.exception.ResourceNotFoundException;
import com.quest.etna.model.Notifications;
import com.quest.etna.repositories.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public List<Notifications> getAllNotifications() {
        return notificationRepository.findAll();
    }

    public Notifications getNotificationById(Integer id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id=" + id));
    }

    public Notifications createNotification(Notifications notification) {
        return notificationRepository.save(notification);
    }

    public Notifications updateNotification(Integer id, Notifications notification) {
        Notifications existingNotification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id=" + id));
        existingNotification.setMessage(notification.getMessage());
        return notificationRepository.save(existingNotification);
    }

    public boolean deleteNotification(Integer id) {
        try {
            notificationRepository.deleteById(id);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
