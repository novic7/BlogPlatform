package com.example.BlogPlatform.repository;

import com.example.BlogPlatform.model.Subscription;
import com.example.BlogPlatform.model.SubscriptionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, SubscriptionId> {

    // Новый метод для поиска ID всех авторов, на которых подписан подписчик
    // (subscriberId)
    @Query("SELECT s.author.id FROM Subscription s WHERE s.subscriber.id = :subscriberId")
    List<Long> findSubscribedAuthorIdsBySubscriberId(@Param("subscriberId") Long subscriberId);
}
