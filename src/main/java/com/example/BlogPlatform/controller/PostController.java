package com.example.BlogPlatform.controller;

import com.example.BlogPlatform.model.Post;
import com.example.BlogPlatform.model.Tag;
import com.example.BlogPlatform.service.PostService;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public String listPosts(Model model) {
        model.addAttribute("posts", postService.findAllPosts());
        return "posts";
    }

    @GetMapping("/tag/{tagName}")
    public String listPostsByTag(@PathVariable @NonNull String tagName, Model model) {
        List<Post> posts = postService.findPostsByTag(tagName);
        model.addAttribute("posts", posts);
        model.addAttribute("currentTag", tagName);
        return "posts";
    }

    @GetMapping("/{id}")
    public String viewPost(
            @PathVariable @NonNull Long id,
            Model model,
            Principal principal // Передаем Principal для проверки прав доступа к приватным постам
    ) {
        Post post = postService.findPostById(id, principal);
        model.addAttribute("post", post);
        return "post";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("post", new Post());
        return "create-post";
    }

    @PostMapping("/create")
    public String createPost(
            @ModelAttribute @NonNull Post post,
            @NonNull Principal principal,
            @RequestParam(value = "tagsString", required = false) String tagsString, // Необязательный параметр
            @RequestParam(value = "isPublic", defaultValue = "false") boolean isPublic) {
        post.setPublic(isPublic);

        List<String> tagNames;
        if (tagsString != null && !tagsString.trim().isEmpty()) {
            tagNames = Arrays.stream(tagsString.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        } else {
            tagNames = List.of();
        }

        postService.savePost(post, principal.getName(), tagNames);
        return "redirect:/posts";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable @NonNull Long id, Model model, Principal principal) {
        // findPostById теперь проверяет права доступа
        Post post = postService.findPostById(id, principal);

        String tagsString = post.getTags().stream().map(Tag::getName).collect(Collectors.joining(", "));

        model.addAttribute("post", post);
        model.addAttribute("tagsString", tagsString);
        return "edit-post";
    }

    @PostMapping("/update/{id}")
    public String updatePost(
            @PathVariable @NonNull Long id,
            @ModelAttribute @NonNull Post updatedPost,
            @RequestParam(value = "tagsString", required = false) String tagsString, // Необязательный параметр
            @RequestParam(value = "isPublic", defaultValue = "false") boolean isPublic,
            @NonNull Principal principal) {

        updatedPost.setPublic(isPublic);

        List<String> tagNames;
        if (tagsString != null && !tagsString.trim().isEmpty()) {
            tagNames = Arrays.stream(tagsString.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        } else {
            tagNames = List.of();
        }

        postService.updatePost(id, updatedPost, principal.getName(), tagNames);
        return "redirect:/posts/" + id;
    }

    @PostMapping("/delete/{id}")
    public String deletePost(@PathVariable @NonNull Long id, @NonNull Principal principal) {
        postService.deletePost(id, principal.getName());
        return "redirect:/posts";
    }
}
