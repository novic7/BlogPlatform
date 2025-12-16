package com.example.BlogPlatform.service;

import com.example.BlogPlatform.model.Subscription;
import com.example.BlogPlatform.model.SubscriptionId;
import com.example.BlogPlatform.model.User;
import com.example.BlogPlatform.repository.SubscriptionRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserService userService; // Добавляем UserService

    // Обновленный конструктор
    public SubscriptionService(SubscriptionRepository subscriptionRepository, UserService userService) {
        this.subscriptionRepository = subscriptionRepository;
        this.userService = userService;
    }

    public void subscribe(@NonNull Subscription subscription) {
        subscriptionRepository.save(subscription);
    }

    // НОВЫЙ МЕТОД: Обработка логики подписки по именам пользователей
    public void subscribeUser(@NonNull String subscriberUsername, @NonNull String authorUsername) {
        // Находим подписчика
        User subscriber = userService.findByUsername(subscriberUsername)
                .orElseThrow(() -> new RuntimeException("Subscriber not found"));

        // Находим автора
        User author = userService.findByUsername(authorUsername)
                .orElseThrow(() -> new RuntimeException("Author not found"));

        // Создаем ID подписки
        SubscriptionId id = new SubscriptionId();
        id.setSubscriberId(subscriber.getId());
        id.setAuthorId(author.getId());

        // Создаем объект подписки
        Subscription subscription = new Subscription();
        subscription.setId(id);
        subscription.setSubscriber(subscriber);
        subscription.setAuthor(author);

        // Сохраняем в базу
        subscriptionRepository.save(subscription);
    }
}
