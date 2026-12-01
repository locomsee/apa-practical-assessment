package com.apa.assessment.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import com.apa.assessment.dto.response.ShortUrlResponse;
import com.apa.assessment.entity.ShortUrl;
import com.apa.assessment.exception.InvalidUrlException;
import com.apa.assessment.exception.ResourceNotFoundException;
import com.apa.assessment.mapper.ShortUrlMapper;
import com.apa.assessment.repository.ShortUrlRepository;
import com.apa.assessment.util.CodeGenerator;
import com.apa.assessment.util.UrlNormalizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class ShortUrlServiceImplTest {

    private static final String BASE_URL = "http://localhost:8080";

    @Mock
    private ShortUrlRepository repository;
    @Mock
    private CodeGenerator codeGenerator;

    private ShortUrlServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ShortUrlServiceImpl(repository, codeGenerator, new ShortUrlMapper(BASE_URL), BASE_URL);
    }

    @Test
    void createStoresNormalisedUrlAndReturnsShortLink() {
        when(repository.findByOriginalUrlHash(any())).thenReturn(Optional.empty());
        when(codeGenerator.generate()).thenReturn("aB3xK9z");
        when(repository.saveAndFlush(any(ShortUrl.class))).thenAnswer(inv -> inv.getArgument(0));

        ShortUrlResponse response = service.create("  HTTPS://Example.COM/Path?q=1#frag ");

        assertThat(response.code()).isEqualTo("aB3xK9z");
        assertThat(response.shortUrl()).isEqualTo("http://localhost:8080/aB3xK9z");
        assertThat(response.originalUrl()).isEqualTo("https://example.com/Path?q=1");
    }

    @Test
    void createReturnsExistingWhenUrlAlreadyShortened() {
        ShortUrl existing = entity("exists1", "https://example.com/");
        when(repository.findByOriginalUrlHash(UrlNormalizer.sha256("https://example.com/")))
                .thenReturn(Optional.of(existing));

        ShortUrlResponse response = service.create("https://example.com");

        assertThat(response.code()).isEqualTo("exists1");
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void createRetriesWhenCodeCollides() {
        when(repository.findByOriginalUrlHash(any())).thenReturn(Optional.empty());
        when(codeGenerator.generate()).thenReturn("dup0001", "fresh02");
        when(repository.saveAndFlush(any(ShortUrl.class)))
                .thenThrow(new DataIntegrityViolationException("dup"))
                .thenAnswer(inv -> inv.getArgument(0));

        ShortUrlResponse response = service.create("https://example.com");

        assertThat(response.code()).isEqualTo("fresh02");
    }

    @Test
    void createReturnsExistingOnConcurrentDuplicate() {
        ShortUrl existing = entity("winner1", "https://example.com/");
        when(repository.findByOriginalUrlHash(any()))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(existing));
        when(codeGenerator.generate()).thenReturn("loser01");
        when(repository.saveAndFlush(any(ShortUrl.class))).thenThrow(new DataIntegrityViolationException("dup"));

        assertThat(service.create("https://example.com").code()).isEqualTo("winner1");
    }

    @Test
    void createRejectsNonHttpSchemes() {
        assertThatThrownBy(() -> service.create("javascript:alert(1)")).isInstanceOf(InvalidUrlException.class);
        assertThatThrownBy(() -> service.create("ftp://example.com")).isInstanceOf(InvalidUrlException.class);
        assertThatThrownBy(() -> service.create("not a url")).isInstanceOf(InvalidUrlException.class);
        assertThatThrownBy(() -> service.create("  ")).isInstanceOf(InvalidUrlException.class);
    }

    @Test
    void createRejectsUrlPointingToThisService() {
        assertThatThrownBy(() -> service.create("http://localhost:8080/abc1234"))
                .isInstanceOf(InvalidUrlException.class);
    }

    @Test
    void resolveReturnsOriginalUrl() {
        when(repository.findByShortenedUrl("aB3xK9z")).thenReturn(Optional.of(entity("aB3xK9z", "https://example.com/")));

        assertThat(service.resolve("aB3xK9z")).isEqualTo("https://example.com/");
    }

    @Test
    void resolveThrowsWhenUnknown() {
        when(repository.findByShortenedUrl("nope123")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.resolve("nope123")).isInstanceOf(ResourceNotFoundException.class);
    }

    private static ShortUrl entity(String code, String url) {
        ShortUrl e = new ShortUrl();
        e.setShortenedUrl(code);
        e.setOriginalUrl(url);
        e.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
        return e;
    }
}
