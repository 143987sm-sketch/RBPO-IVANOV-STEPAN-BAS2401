package com.example.controller;

import com.example.model.Article;
import com.example.model.EditionIssue;
import com.example.service.ArticleService;
import com.example.service.EditionIssueService;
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

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/edition-issues")
public class EditionIssueController {

    private final EditionIssueService issueService;
    private final ArticleService articleService;

    public EditionIssueController(EditionIssueService issueService, ArticleService articleService) {
        this.issueService = issueService;
        this.articleService = articleService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EditionIssue create(@RequestBody IssueRequest body) {
        if (body.issueDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "issueDate is required");
        }
        return issueService.create(body.issueDate(), resolveArticles(body.articleIds()));
    }

    @GetMapping
    public List<EditionIssue> getAll() {
        return issueService.getAll();
    }

    @GetMapping("/{id}")
    public EditionIssue getById(@PathVariable Long id) {
        return issueService.getById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "edition issue not found"));
    }

    @PutMapping("/{id}")
    public EditionIssue update(@PathVariable Long id, @RequestBody IssueRequest body) {
        EditionIssue updated = issueService.update(
                id,
                body.issueDate(),
                body.articleIds() == null ? null : resolveArticles(body.articleIds())
        );
        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "edition issue not found");
        }
        return updated;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!issueService.delete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "edition issue not found");
        }
    }

    // Business operation #4: assign article to issue
    @PostMapping("/{id}/assign-article")
    public EditionIssue assignArticle(@PathVariable Long id, @RequestBody AssignArticleRequest body) {
        if (body.articleId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "articleId is required");
        }
        try {
            EditionIssue updated = issueService.assignArticle(id, body.articleId());
            if (updated == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "edition issue or article not found");
            }
            return updated;
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // Business operation #5: publish issue
    @PostMapping("/{id}/publish")
    public EditionIssue publish(@PathVariable Long id) {
        try {
            EditionIssue updated = issueService.publish(id);
            if (updated == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "edition issue not found");
            }
            return updated;
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    private List<Article> resolveArticles(List<Long> articleIds) {
        List<Article> articles = new ArrayList<>();
        if (articleIds == null) {
            return articles;
        }
        for (Long articleId : articleIds) {
            Article article = articleService.getById(articleId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "article not found: " + articleId));
            articles.add(article);
        }
        return articles;
    }

    public record IssueRequest(java.time.LocalDate issueDate, List<Long> articleIds) {
    }

    public record AssignArticleRequest(Long articleId) {
    }
}