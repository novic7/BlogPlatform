package com.example.BlogPlatform.controller;

import com.example.BlogPlatform.service.PostService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class HomeController {

    private final PostService postService;

    public HomeController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/home")
    public String home(Model model, Principal principal) {
        // Используем principal, чтобы получить ленту постов только от подписок
        if (principal != null) {
            String username = principal.getName();
            model.addAttribute("posts", postService.findPostsForUserFeed(username));
            return "home"; // Шаблон home.html теперь должен отображать список постов
        }
        return "redirect:/login"; // Если пользователь не залогинен, отправляем на вход
    }
}
