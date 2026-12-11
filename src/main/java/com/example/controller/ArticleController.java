package com.example.controller;

import com.example.model.Article;
import com.example.model.EditorialSection;
import com.example.model.User;
import com.example.service.ArticleService;
import com.example.service.EditorialSectionService;
import com.example.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;
    private final UserService userService;
    private final EditorialSectionService sectionService;

    public ArticleController(
            ArticleService articleService,
            UserService userService,
            EditorialSectionService sectionService
    ) {
        this.articleService = articleService;
        this.userService = userService;
        this.sectionService = sectionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Article create(@RequestBody ArticleRequest body) {
        return applyAndCreate(body);
    }

    @GetMapping
    public List<Article> getAll() {
        return articleService.getAll();
    }

    @GetMapping("/{id}")
    public Article getById(@PathVariable Long id) {
        return articleService.getById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "article not found"));
    }

    @PutMapping("/{id}")
    public Article update(@PathVariable Long id, @RequestBody ArticleRequest body) {
        if (body.title() == null || body.title().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title is required");
        }
        User author = userService.getById(body.authorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "author not found"));
        EditorialSection section = sectionService.getById(body.sectionId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "section not found"));

        Article updated = articleService.update(id, body.title(), body.text(), author, section);
        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "article not found");
        }
        return updated;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!articleService.delete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "article not found");
        }
    }

    // Business operation #1: submit article for editorial review
    @PostMapping("/{id}/submit-for-review")
    public Article submitForReview(@PathVariable Long id) {
        try {
            Article updated = articleService.submitForReview(id);
            if (updated == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "article not found");
            }
            return updated;
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // Business operation #3: publish approved article
    @PostMapping("/{id}/publish")
    public Article publish(@PathVariable Long id) {
        try {
            Article updated = articleService.publish(id);
            if (updated == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "article not found");
            }
            return updated;
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    private Article applyAndCreate(ArticleRequest body) {
        if (body.title() == null || body.title().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title is required");
        }
        User author = userService.getById(body.authorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "author not found"));
        EditorialSection section = sectionService.getById(body.sectionId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "section not found"));
        return articleService.create(body.title(), body.text(), author, section);
    }

    public record ArticleRequest(String title, String text, Long authorId, Long sectionId) {
    }
}