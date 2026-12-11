package com.example.service;

import com.example.model.Article;
import com.example.model.Article.Status;
import com.example.model.EditorialReview;
import com.example.model.EditorialReview.Decision;
import com.example.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class EditorialReviewService {

    @PersistenceContext
    private EntityManager em;

    @Transactional
    public EditorialReview create(Decision decision, String remarks, Article article, User reviewer) {
        EditorialReview review = new EditorialReview();
        review.setDecision(decision);
        review.setRemarks(remarks);
        review.setArticle(article);
        review.setReviewer(reviewer);
        review.setReviewedAt(Instant.now());
        em.persist(review);
        return review;
    }

    public List<EditorialReview> getAll() {
        return em.createQuery(
                        "select distinct r from EditorialReview r "
                                + "join fetch r.article "
                                + "join fetch r.reviewer",
                        EditorialReview.class
                )
                .getResultList();
    }

    public Optional<EditorialReview> getById(Long id) {
        List<EditorialReview> list = em.createQuery(
                        "select distinct r from EditorialReview r "
                                + "join fetch r.article "
                                + "join fetch r.reviewer "
                                + "where r.id = :id",
                        EditorialReview.class
                )
                .setParameter("id", id)
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.getFirst());
    }

    public boolean existsForArticleAndReviewer(Long articleId, Long reviewerId) {
        Long count = em.createQuery(
                        "select count(r) from EditorialReview r where r.article.id = :articleId and r.reviewer.id = :reviewerId",
                        Long.class
                )
                .setParameter("articleId", articleId)
                .setParameter("reviewerId", reviewerId)
                .getSingleResult();
        return count != null && count > 0;
    }

    @Transactional
    public EditorialReview setForArticleAndReviewer(
            Decision decision,
            String remarks,
            Article article,
            User reviewer
    ) {
        List<EditorialReview> existing = em.createQuery(
                        "select r from EditorialReview r where r.article.id = :articleId and r.reviewer.id = :reviewerId",
                        EditorialReview.class
                )
                .setParameter("articleId", article.getId())
                .setParameter("reviewerId", reviewer.getId())
                .setMaxResults(1)
                .getResultList();

        if (existing.isEmpty()) {
            return create(decision, remarks, article, reviewer);
        }
        EditorialReview review = existing.getFirst();
        review.setDecision(decision);
        review.setRemarks(remarks);
        review.setReviewedAt(Instant.now());
        return review;
    }

    @Transactional
    public EditorialReview update(Long id, Decision decision, String remarks, Article article, User reviewer) {
        EditorialReview existing = em.find(EditorialReview.class, id);
        if (existing == null) {
            return null;
        }
        existing.setDecision(decision);
        existing.setRemarks(remarks);
        existing.setArticle(article);
        existing.setReviewer(reviewer);
        existing.setReviewedAt(Instant.now());
        return existing;
    }

    @Transactional
    public boolean delete(Long id) {
        EditorialReview existing = em.find(EditorialReview.class, id);
        if (existing == null) {
            return false;
        }
        em.remove(existing);
        return true;
    }

    @Transactional
    public Article applyDecision(Long reviewId) {
        EditorialReview review = em.find(EditorialReview.class, reviewId);
        if (review == null) {
            return null;
        }
        Article article = review.getArticle();
        if (article.getStatus() != Status.IN_REVIEW) {
            throw new IllegalStateException("article must be in review to apply editorial decision");
        }
        Status nextStatus = switch (review.getDecision()) {
            case APPROVED -> Status.APPROVED;
            case REJECTED -> Status.REJECTED;
            case NEEDS_REVISION -> Status.DRAFT;
        };
        article.setStatus(nextStatus);
        return article;
    }
}