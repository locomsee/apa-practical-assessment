package com.apa.assessment.service.impl;

import java.net.URI;
import java.util.List;

import com.apa.assessment.dto.response.ShortUrlResponse;
import com.apa.assessment.entity.ShortUrl;
import com.apa.assessment.exception.InvalidUrlException;
import com.apa.assessment.exception.ResourceNotFoundException;
import com.apa.assessment.mapper.ShortUrlMapper;
import com.apa.assessment.repository.ShortUrlRepository;
import com.apa.assessment.service.ShortUrlService;
import com.apa.assessment.util.CodeGenerator;
import com.apa.assessment.util.UrlNormalizer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ShortUrlServiceImpl implements ShortUrlService {

    static final int MAX_CODE_ATTEMPTS = 5;

    private final ShortUrlRepository repository;
    private final CodeGenerator codeGenerator;
    private final ShortUrlMapper mapper;
    private final String selfHost;

    public ShortUrlServiceImpl(ShortUrlRepository repository,
                               CodeGenerator codeGenerator,
                               ShortUrlMapper mapper,
                               @Value("${app.base-url}") String baseUrl) {
        this.repository = repository;
        this.codeGenerator = codeGenerator;
        this.mapper = mapper;
        this.selfHost = URI.create(baseUrl).getHost();
    }

    // Intentionally not @Transactional: a unique-constraint violation must be caught
    // outside the transaction that raised it so the retry runs on a clean session.
    @Override
    public ShortUrlResponse create(String url) {
        String normalized = UrlNormalizer.normalize(url);
        if (selfHost != null && selfHost.equalsIgnoreCase(UrlNormalizer.host(normalized))) {
            throw new InvalidUrlException("Cannot shorten a URL that points to this service");
        }
        String hash = UrlNormalizer.sha256(normalized);

        return repository.findByOriginalUrlHash(hash)
                .map(mapper::toResponse)
                .orElseGet(() -> insert(normalized, hash));
    }

    private ShortUrlResponse insert(String normalized, String hash) {
        for (int attempt = 1; attempt <= MAX_CODE_ATTEMPTS; attempt++) {
            ShortUrl entity = new ShortUrl();
            entity.setOriginalUrl(normalized);
            entity.setOriginalUrlHash(hash);
            entity.setShortenedUrl(codeGenerator.generate());
            try {
                return mapper.toResponse(repository.saveAndFlush(entity));
            } catch (DataIntegrityViolationException e) {
                // Either a concurrent request stored the same URL, or the code collided.
                var existing = repository.findByOriginalUrlHash(hash);
                if (existing.isPresent()) {
                    return mapper.toResponse(existing.get());
                }
                log.warn("Short code collision on attempt {}", attempt);
            }
        }
        throw new IllegalStateException("Could not generate a unique short code");
    }

    @Override
    public String resolve(String code) {
        return repository.findByShortenedUrl(code)
                .map(ShortUrl::getOriginalUrl)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found: " + code));
    }

    @Override
    public List<ShortUrlResponse> list() {
        return repository.findAllByOrderByCreatedAtDescIdDesc().stream()
                .map(mapper::toResponse)
                .toList();
    }
}
