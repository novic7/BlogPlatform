package com.example.BlogPlatform.service;

import com.example.BlogPlatform.model.Tag;
import com.example.BlogPlatform.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull; // Добавьте этот импорт
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TagService {

    @Autowired
    private TagRepository tagRepository;

    public List<Tag> findAllTags() {
        return tagRepository.findAll();
    }

    public void saveTag(@NonNull Tag tag) { // Добавьте @NonNull здесь
        tagRepository.save(tag);
    }
}
