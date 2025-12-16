package com.example.BlogPlatform.controller;

import com.example.BlogPlatform.model.Comment;
import com.example.BlogPlatform.service.CommentService;
import org.springframework.lang.NonNull; // Добавьте этот импорт
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.security.Principal;

@Controller
@RequestMapping("/comments")
public class CommentController {

    // Лучше использовать конструкторную инъекцию здесь тоже
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/add")
    public String addComment(@RequestParam @NonNull Long postId, // @NonNull здесь
            @ModelAttribute @NonNull Comment comment, // @NonNull здесь
            @NonNull Principal principal) { // @NonNull здесь
        String username = principal.getName();
        commentService.saveComment(comment, postId, username);
        return "redirect:/posts/" + postId;
    }
}
