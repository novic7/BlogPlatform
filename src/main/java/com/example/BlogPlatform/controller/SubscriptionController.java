package com.example.BlogPlatform.controller;

import com.example.BlogPlatform.service.SubscriptionService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping("/subscribe")
    public String subscribeToAuthor(@RequestParam String authorUsername, Principal principal,
            RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }

        String subscriberUsername = principal.getName();

        if (subscriberUsername.equals(authorUsername)) {
            redirectAttributes.addFlashAttribute("error", "Вы не можете подписаться на самого себя.");
            return "redirect:/posts"; // Или куда-либо еще, где пользователь находится
        }

        try {
            subscriptionService.subscribeUser(subscriberUsername, authorUsername);
            redirectAttributes.addFlashAttribute("success", "Вы успешно подписались на " + authorUsername);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка подписки: " + e.getMessage());
        }

        return "redirect:/posts"; // Перенаправляем обратно на список постов
    }

    // В реальном приложении здесь также нужна логика для отписки (unsubscribe)
}
