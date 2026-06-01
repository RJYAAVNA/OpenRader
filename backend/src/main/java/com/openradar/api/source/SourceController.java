package com.openradar.api.source;

import com.openradar.api.content.RssFetchResult;
import com.openradar.api.content.RssFetchService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sources")
public class SourceController {
    private final SourceService sourceService;
    private final RssFetchService rssFetchService;

    public SourceController(SourceService sourceService, RssFetchService rssFetchService) {
        this.sourceService = sourceService;
        this.rssFetchService = rssFetchService;
    }

    @GetMapping
    public List<SourceResponse> list() {
        return sourceService.list();
    }

    @PostMapping
    public SourceResponse create(@Valid @RequestBody SourceRequest request) {
        return sourceService.create(request);
    }

    @PutMapping("/{id}")
    public SourceResponse update(@PathVariable Long id, @Valid @RequestBody SourceRequest request) {
        return sourceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        sourceService.delete(id);
    }

    @PostMapping("/{id}/fetch")
    public RssFetchResult fetchOne(@PathVariable Long id) {
        return rssFetchService.fetchSource(id);
    }
}
