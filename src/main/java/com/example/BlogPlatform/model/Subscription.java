package com.example.BlogPlatform.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Subscription {

    @EmbeddedId
    private SubscriptionId id;

    @ManyToOne
    @MapsId("subscriberId")
    @JoinColumn(name = "subscriber_id")
    private User subscriber; // Тот, кто подписывается

    @ManyToOne
    @MapsId("authorId")
    @JoinColumn(name = "author_id")
    private User author; // Тот, на кого подписываются

    private LocalDateTime subscribedAt = LocalDateTime.now();

    // Геттеры, сеттеры, конструкторы...
    public Subscription() {
    }

    // ... (добавьте геттеры и сеттеры)
    public SubscriptionId getId() {
        return id;
    }

    public void setId(SubscriptionId id) {
        this.id = id;
    }

    public User getSubscriber() {
        return subscriber;
    }

    public void setSubscriber(User subscriber) {
        this.subscriber = subscriber;
    }

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public LocalDateTime getSubscribedAt() {
        return subscribedAt;
    }

    public void setSubscribedAt(LocalDateTime subscribedAt) {
        this.subscribedAt = subscribedAt;
    }
}
