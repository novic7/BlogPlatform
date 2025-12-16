package com.example.BlogPlatform.service;

import com.example.BlogPlatform.model.Post;
import com.example.BlogPlatform.model.Tag;
import com.example.BlogPlatform.model.User;
import com.example.BlogPlatform.repository.PostRepository;
import com.example.BlogPlatform.repository.SubscriptionRepository;
import com.example.BlogPlatform.repository.TagRepository;
import jakarta.transaction.Transactional;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import java.security.Principal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserService userService;
    private final SubscriptionRepository subscriptionRepository;
    private final TagRepository tagRepository;

    public PostService(PostRepository postRepository, UserService userService,
            SubscriptionRepository subscriptionRepository, TagRepository tagRepository) {
        this.postRepository = postRepository;
        this.userService = userService;
        this.subscriptionRepository = subscriptionRepository;
        this.tagRepository = tagRepository;
    }

    // Возвращает только публичные посты
    public List<Post> findAllPosts() {
        return postRepository.findByIsPublicTrue();
    }

    // Проверяет права доступа к приватным постам
    public Post findPostById(@NonNull Long id, Principal principal) {
        Post post = postRepository.findById(id).orElse(null);

        if (post != null && !post.isPublic()) {
            if (principal == null || !post.getAuthor().getUsername().equals(principal.getName())) {
                throw new SecurityException("Access Denied: This is a private post.");
            }
        }
        return post;
    }

    @Transactional
    public void savePost(@NonNull Post post, @NonNull String username, List<String> tagNames) {
        User author = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Author not found"));
        post.setAuthor(author);

        Set<Tag> tags = new HashSet<>();
        for (String tagName : tagNames) {
            Optional<Tag> existingTag = tagRepository.findByName(tagName);
            Tag tag = existingTag.orElseGet(() -> {
                Tag newTag = new Tag();
                newTag.setName(tagName);
                return tagRepository.save(newTag);
            });
            tags.add(tag);
        }
        post.setTags(tags);
        postRepository.save(post);
    }

    // Получить посты автора для его личного кабинета (включая приватные)
    public List<Post> findPostsForAuthor(String username) {
        return postRepository.findByAuthorUsername(username);
    }

    // Лента постов на основе подписок (только публичные посты)
    public List<Post> findPostsForUserFeed(@NonNull String username) {
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Long> subscribedAuthorIds = subscriptionRepository.findSubscribedAuthorIdsBySubscriberId(user.getId());

        if (subscribedAuthorIds.isEmpty()) {
            return List.of();
        }

        List<Post> allPosts = postRepository.findByIsPublicTrue();

        return allPosts.stream()
                .filter(p -> subscribedAuthorIds.contains(p.getAuthor().getId()))
                .collect(Collectors.toList());
    }

    // Фильтрация по тегу
    public List<Post> findPostsByTag(@NonNull String tagName) {
        Optional<Tag> tagOpt = tagRepository.findByName(tagName);
        if (tagOpt.isPresent()) {
            return List.copyOf(tagOpt.get().getPosts());
        }
        return List.of();
    }

    // Обновление поста
    @Transactional
    public void updatePost(@NonNull Long postId, @NonNull Post updatedDetails, @NonNull String username,
            List<String> tagNames) {
        Post existingPost = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        if (!existingPost.getAuthor().getUsername().equals(username)) {
            throw new SecurityException("User is not authorized to edit this post");
        }

        existingPost.setTitle(updatedDetails.getTitle());
        existingPost.setContent(updatedDetails.getContent());
        existingPost.setPublic(updatedDetails.isPublic()); // Устанавливаем статус видимости

        Set<Tag> tags = new HashSet<>();
        for (String tagName : tagNames) {
            Optional<Tag> existingTag = tagRepository.findByName(tagName);
            Tag tag = existingTag.orElseGet(() -> {
                Tag newTag = new Tag();
                newTag.setName(tagName);
                return tagRepository.save(newTag);
            });
            tags.add(tag);
        }
        existingPost.setTags(tags);

        postRepository.save(existingPost);
    }

    // Удаление поста
    public void deletePost(@NonNull Long postId, @NonNull String username) {
        Post existingPost = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        if (!existingPost.getAuthor().getUsername().equals(username)) {
            throw new SecurityException("User is not authorized to delete this post");
        }

        postRepository.delete(existingPost);
    }
}
