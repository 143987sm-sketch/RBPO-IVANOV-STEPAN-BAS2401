package com.example.service;

import com.example.model.Article;
import com.example.model.EditionIssue;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EditionIssueService {

    @PersistenceContext
    private EntityManager em;

    @Transactional
    public EditionIssue create(LocalDate issueDate, List<Article> articles) {
        EditionIssue issue = new EditionIssue();
        issue.setIssueDate(issueDate);
        issue.setStatus(EditionIssue.Status.PLANNED);
        issue.setArticles(articles == null ? new ArrayList<>() : new ArrayList<>(articles));
        em.persist(issue);
        return issue;
    }

    public List<EditionIssue> getAll() {
        return em.createQuery("select i from EditionIssue i", EditionIssue.class).getResultList();
    }

    public Optional<EditionIssue> getById(Long id) {
        List<EditionIssue> list = em.createQuery(
                        "select distinct i from EditionIssue i "
                                + "left join fetch i.articles "
                                + "where i.id = :id",
                        EditionIssue.class
                )
                .setParameter("id", id)
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.getFirst());
    }

    @Transactional
    public EditionIssue update(Long id, LocalDate issueDate, List<Article> articles) {
        EditionIssue existing = em.find(EditionIssue.class, id);
        if (existing == null) {
            return null;
        }
        if (issueDate != null) {
            existing.setIssueDate(issueDate);
        }
        if (articles != null) {
            existing.setArticles(new ArrayList<>(articles));
        }
        return existing;
    }

    @Transactional
    public boolean delete(Long id) {
        EditionIssue existing = em.find(EditionIssue.class, id);
        if (existing == null) {
            return false;
        }
        em.remove(existing);
        return true;
    }

    @Transactional
    public EditionIssue assignArticle(Long issueId, Long articleId) {
        EditionIssue issue = em.find(EditionIssue.class, issueId);
        if (issue == null) {
            return null;
        }
        if (issue.getStatus() == EditionIssue.Status.PUBLISHED) {
            throw new IllegalStateException("cannot modify a published issue");
        }
        Article article = em.find(Article.class, articleId);
        if (article == null) {
            return null;
        }
        if (article.getStatus() != Article.Status.APPROVED && article.getStatus() != Article.Status.PUBLISHED) {
            throw new IllegalStateException("only approved or published articles can be added to an issue");
        }
        boolean exists = issue.getArticles().stream().anyMatch(a -> a.getId().equals(articleId));
        if (exists) {
            throw new IllegalStateException("article already assigned to this issue");
        }
        issue.getArticles().add(article);
        if (issue.getStatus() == EditionIssue.Status.PLANNED) {
            issue.setStatus(EditionIssue.Status.IN_LAYOUT);
        }
        return issue;
    }

    @Transactional
    public EditionIssue publish(Long issueId) {
        EditionIssue issue = em.find(EditionIssue.class, issueId);
        if (issue == null) {
            return null;
        }
        if (issue.getStatus() == EditionIssue.Status.PUBLISHED) {
            throw new IllegalStateException("issue is already published");
        }
        if (issue.getArticles().isEmpty()) {
            throw new IllegalStateException("issue must contain at least one article");
        }
        for (Article article : issue.getArticles()) {
            if (article.getStatus() != Article.Status.PUBLISHED) {
                throw new IllegalStateException("all issue articles must be published before release");
            }
        }
        issue.setStatus(EditionIssue.Status.PUBLISHED);
        return issue;
    }
}