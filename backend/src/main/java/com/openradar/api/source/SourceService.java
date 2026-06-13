package com.openradar.api.source;

import com.openradar.api.content.ContentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class SourceService {
    private final SourceRepository sourceRepository;
    private final ContentRepository contentRepository;

    public SourceService(SourceRepository sourceRepository, ContentRepository contentRepository) {
        this.sourceRepository = sourceRepository;
        this.contentRepository = contentRepository;
    }

    @Transactional(readOnly = true)
    public List<SourceResponse> list() {
        return sourceRepository.findAll().stream()
                .map(SourceResponse::from)
                .toList();
    }

    @Transactional
    public SourceResponse create(SourceRequest request) {
        sourceRepository.findByUrl(request.url()).ifPresent(source -> {
            throw new IllegalArgumentException("Source url already exists");
        });
        Source source = new Source();
        apply(source, request);
        return SourceResponse.from(sourceRepository.save(source));
    }

    @Transactional
    public SourceResponse update(Long id, SourceRequest request) {
        Source source = getEntity(id);
        sourceRepository.findByUrl(request.url())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Source url already exists");
                });
        apply(source, request);
        return SourceResponse.from(sourceRepository.save(source));
    }

    @Transactional
    public void delete(Long id) {
        Source source = getEntity(id);
        contentRepository.deleteBySource(source);
        sourceRepository.delete(source);
    }

    @Transactional(readOnly = true)
    public Source getEntity(Long id) {
        return sourceRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Source not found: " + id));
    }

    private void apply(Source source, SourceRequest request) {
        source.setName(request.name().trim());
        source.setUrl(request.url().trim());
        source.setCategory(request.category().trim());
        source.setGroupName(request.groupName().trim());
        source.setEnabled(request.enabled());
    }
}
