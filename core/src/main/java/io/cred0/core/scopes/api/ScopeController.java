package io.cred0.core.scopes.api;

import java.util.List;
import java.util.UUID;

import io.cred0.core.scopes.service.ScopeCatalogService;
import lombok.RequiredArgsConstructor;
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

@RestController
@RequestMapping("/admin/scopes")
@RequiredArgsConstructor
public class ScopeController {

    private final ScopeCatalogService scopes;

    @GetMapping
    public ScopeList findAll() {
        return new ScopeList(scopes.findAll().stream().map(ScopeResponseMapper::toDto).toList());
    }

    @GetMapping("/{id}")
    public ScopeResponse findById(@PathVariable UUID id) {
        return ScopeResponseMapper.toDto(scopes.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ScopeResponse create(@RequestBody ScopeRequest request) {
        return ScopeResponseMapper.toDto(scopes.create(request.name(), request.description()));
    }

    @PutMapping("/{id}")
    public ScopeResponse update(@PathVariable UUID id, @RequestBody ScopeRequest request) {
        return ScopeResponseMapper.toDto(scopes.update(id, request.name(), request.description()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        scopes.delete(id);
    }

    public record ScopeRequest(String name, String description) {
    }

    public record ScopeResponse(UUID id, String name, String description) {
    }

    public record ScopeList(List<ScopeResponse> scopes) {
    }
}
