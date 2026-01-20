package com.quest.etna.model;

import javax.persistence.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "notification")
public class Notifications {

    public enum NotificationType {
        MESSAGE,
        CONNECTION_REQUEST,
        CONNECTION_ACCEPTED,
        CONNECTION_REJECTED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    @Column(nullable = false, length = 255)
    private String message;

    @Enumerated(EnumType.STRING)
    private NotificationType type;

    @Column(nullable = false, columnDefinition = "DATETIME")
    private LocalDateTime creationDate;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public Notifications() {}

    public Notifications(String message, NotificationType type, User user) {
        this.message = message;
        this.type = type;
        this.user = user;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    @PrePersist
    protected void onCreate() {
        creationDate = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", message='" + message + '\'' +
                ", type=" + type +
                ", creationDate=" + creationDate +
                ", user=" + user +
                '}';
    }
}
