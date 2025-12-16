package com.example.BlogPlatform.repository;

import com.example.BlogPlatform.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {
}
