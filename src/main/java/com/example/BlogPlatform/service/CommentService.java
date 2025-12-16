package com.example.BlogPlatform.service;

import com.example.BlogPlatform.model.Comment;
import com.example.BlogPlatform.model.Post; // Ошибка 1: Отсутствует импорт Post
import com.example.BlogPlatform.model.User; // Ошибка 2: Отсутствует импорт User
import com.example.BlogPlatform.repository.CommentRepository; // Ошибка 3: Отсутствует импорт CommentRepository
import com.example.BlogPlatform.repository.PostRepository; // Ошибка 4: Отсутствует импорт PostRepository
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

@Service
public class CommentService {

    // Ошибка 5: Отсутствуют определения полей класса
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserService userService;

    // Конструктор для внедрения зависимостей (как мы делали ранее)
    public CommentService(CommentRepository commentRepository, PostRepository postRepository, UserService userService) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userService = userService;
    }

    // Добавьте @NonNull ко всем параметрам
    public void saveComment(@NonNull Comment comment, @NonNull Long postId, @NonNull String username) {
        Post post = postRepository.findById(postId).orElseThrow(() -> new RuntimeException("Post not found"));
        User author = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Author not found"));

        comment.setPost(post);
        comment.setAuthor(author);
        commentRepository.save(comment);
    }
}
