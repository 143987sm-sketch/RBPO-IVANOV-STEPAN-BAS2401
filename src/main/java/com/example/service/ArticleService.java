package com.example.service;

import com.example.model.Article;
import com.example.model.Article.Status;
import com.example.model.EditorialSection;
import com.example.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ArticleService {

    @PersistenceContext
    private EntityManager em;

    @Transactional
    public Article create(String title, String text, User author, EditorialSection section) {
        Article article = new Article();
        article.setTitle(title);
        article.setText(text);
        article.setAuthor(author);
        article.setSection(section);
        article.setStatus(Status.DRAFT);
        em.persist(article);
        return article;
    }

    public List<Article> getAll() {
        return em.createQuery("select a from Article a", Article.class).getResultList();
    }

    public Optional<Article> getById(Long id) {
        List<Article> list = em.createQuery(
                        "select distinct a from Article a "
                                + "left join fetch a.author "
                                + "left join fetch a.section "
                                + "where a.id = :id",
                        Article.class
                )
                .setParameter("id", id)
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.getFirst());
    }

    @Transactional
    public Article update(Long id, String title, String text, User author, EditorialSection section) {
        Article existing = em.find(Article.class, id);
        if (existing == null) {
            return null;
        }
        existing.setTitle(title);
        existing.setText(text);
        existing.setAuthor(author);
        existing.setSection(section);
        return existing;
    }

    @Transactional
    public boolean delete(Long id) {
        Article existing = em.find(Article.class, id);
        if (existing == null) {
            return false;
        }
        em.remove(existing);
        return true;
    }

    @Transactional
    public Article submitForReview(Long articleId) {
        Article article = em.find(Article.class, articleId);
        if (article == null) {
            return null;
        }
        if (article.getStatus() != Status.DRAFT && article.getStatus() != Status.REJECTED) {
            throw new IllegalStateException("article must be draft or rejected to submit for review");
        }
        article.setStatus(Status.IN_REVIEW);
        return article;
    }

    @Transactional
    public Article publish(Long articleId) {
        Article article = em.find(Article.class, articleId);
        if (article == null) {
            return null;
        }
        if (article.getStatus() != Status.APPROVED) {
            throw new IllegalStateException("only approved articles can be published");
        }
        EditorialSection section = article.getSection();
        if (!section.isAvailableForPublication()) {
            throw new IllegalStateException("section is not available for publication");
        }
        article.setStatus(Status.PUBLISHED);
        return article;
    }

}