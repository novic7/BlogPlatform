package com.example.BlogPlatform.repository;

import com.example.BlogPlatform.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    // Найти все публичные посты
    List<Post> findByIsPublicTrue();

    // Найти все посты конкретного автора (для его личного просмотра)
    List<Post> findByAuthorUsername(String username);
}
