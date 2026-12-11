package com.example.controller;

import com.example.model.EditorialSection;
import com.example.service.EditorialSectionService;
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
@RequestMapping("/api/editorial-sections")
public class EditorialSectionController {

    private final EditorialSectionService sectionService;

    public EditorialSectionController(EditorialSectionService sectionService) {
        this.sectionService = sectionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EditorialSection create(@RequestBody EditorialSection body) {
        if (body.getName() == null || body.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name is required");
        }
        if (sectionService.existsByName(body.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "section already exists");
        }
        return sectionService.create(body);
    }

    @GetMapping
    public List<EditorialSection> getAll() {
        return sectionService.getAll();
    }

    @GetMapping("/{id}")
    public EditorialSection getById(@PathVariable Long id) {
        return sectionService.getById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "section not found"));
    }

    @PutMapping("/{id}")
    public EditorialSection update(@PathVariable Long id, @RequestBody EditorialSection body) {
        if (body.getName() == null || body.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name is required");
        }
        EditorialSection existing = sectionService.getById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "section not found"));
        if (!existing.getName().equals(body.getName()) && sectionService.existsByName(body.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "section already exists");
        }
        EditorialSection updated = sectionService.update(id, body.getName(), body.isAvailableForPublication());
        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "section not found");
        }
        return updated;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!sectionService.delete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "section not found");
        }
    }
}