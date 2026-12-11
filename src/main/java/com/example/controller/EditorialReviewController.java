package com.example.controller;

import com.example.model.Article;
import com.example.model.EditorialReview;
import com.example.model.EditorialReview.Decision;
import com.example.model.User;
import com.example.service.ArticleService;
import com.example.service.EditorialReviewService;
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
@RequestMapping("/api/editorial-reviews")
public class EditorialReviewController {

    private final EditorialReviewService reviewService;
    private final ArticleService articleService;
    private final UserService userService;

    public EditorialReviewController(
            EditorialReviewService reviewService,
            ArticleService articleService,
            UserService userService
    ) {
        this.reviewService = reviewService;
        this.articleService = articleService;
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EditorialReview create(@RequestBody ReviewRequest body) {
        validateDecision(body.decision());
        if (reviewService.existsForArticleAndReviewer(body.articleId(), body.reviewerId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "review for this article/reviewer already exists");
        }
        Article article = articleService.getById(body.articleId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "article not found"));
        User reviewer = userService.getById(body.reviewerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "reviewer not found"));
        return reviewService.create(body.decision(), body.remarks(), article, reviewer);
    }

    // Business operation #5 analogue: set (create or update) review by article/reviewer
    @PostMapping("/set")
    public EditorialReview set(@RequestBody ReviewRequest body) {
        validateDecision(body.decision());
        Article article = articleService.getById(body.articleId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "article not found"));
        User reviewer = userService.getById(body.reviewerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "reviewer not found"));
        return reviewService.setForArticleAndReviewer(body.decision(), body.remarks(), article, reviewer);
    }

    // Business operation #2: apply review decision to article status
    @PostMapping("/{id}/apply-decision")
    public Article applyDecision(@PathVariable Long id) {
        try {
            Article article = reviewService.applyDecision(id);
            if (article == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "review not found");
            }
            return article;
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @GetMapping
    public List<EditorialReview> getAll() {
        return reviewService.getAll();
    }

    @GetMapping("/{id}")
    public EditorialReview getById(@PathVariable Long id) {
        return reviewService.getById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "review not found"));
    }

    @PutMapping("/{id}")
    public EditorialReview update(@PathVariable Long id, @RequestBody ReviewRequest body) {
        validateDecision(body.decision());
        Article article = articleService.getById(body.articleId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "article not found"));
        User reviewer = userService.getById(body.reviewerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "reviewer not found"));
        EditorialReview updated = reviewService.update(id, body.decision(), body.remarks(), article, reviewer);
        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "review not found");
        }
        return updated;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!reviewService.delete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "review not found");
        }
    }

    private void validateDecision(Decision decision) {
        if (decision == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "decision is required");
        }
    }

    public record ReviewRequest(Decision decision, String remarks, Long articleId, Long reviewerId) {
    }
}