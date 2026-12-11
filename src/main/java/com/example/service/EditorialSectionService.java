package com.example.service;

import com.example.model.EditorialSection;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EditorialSectionService {

    @PersistenceContext
    private EntityManager em;

    @Transactional
    public EditorialSection create(EditorialSection section) {
        section.setId(null);
        em.persist(section);
        return section;
    }

    public List<EditorialSection> getAll() {
        return em.createQuery("select s from EditorialSection s", EditorialSection.class).getResultList();
    }

    public Optional<EditorialSection> getById(Long id) {
        return Optional.ofNullable(em.find(EditorialSection.class, id));
    }

    public boolean existsByName(String name) {
        Long count = em.createQuery("select count(s) from EditorialSection s where s.name = :name", Long.class)
                .setParameter("name", name)
                .getSingleResult();
        return count != null && count > 0;
    }

    @Transactional
    public EditorialSection getOrCreateByName(String rawName) {
        String name = normalizeName(rawName);
        if (name.isBlank()) {
            throw new IllegalArgumentException("section name is blank");
        }
        List<EditorialSection> found = em.createQuery(
                        "select s from EditorialSection s where s.name = :name",
                        EditorialSection.class
                )
                .setParameter("name", name)
                .setMaxResults(1)
                .getResultList();
        if (!found.isEmpty()) {
            return found.getFirst();
        }

        EditorialSection section = new EditorialSection();
        section.setName(name);
        em.persist(section);
        return section;
    }

    @Transactional
    public EditorialSection update(Long id, String name, Boolean availableForPublication) {
        EditorialSection existing = em.find(EditorialSection.class, id);
        if (existing == null) {
            return null;
        }
        if (name != null) {
            existing.setName(name);
        }
        if (availableForPublication != null) {
            existing.setAvailableForPublication(availableForPublication);
        }
        return existing;
    }

    @Transactional
    public boolean delete(Long id) {
        EditorialSection existing = em.find(EditorialSection.class, id);
        if (existing == null) {
            return false;
        }
        em.remove(existing);
        return true;
    }

    private String normalizeName(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().replaceAll("\\s+", " ");
    }
}