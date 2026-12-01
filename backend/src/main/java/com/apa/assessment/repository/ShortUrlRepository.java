package com.apa.assessment.repository;

import java.util.List;
import java.util.Optional;

import com.apa.assessment.entity.ShortUrl;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {

    Optional<ShortUrl> findByShortenedUrl(String shortenedUrl);

    Optional<ShortUrl> findByOriginalUrlHash(String originalUrlHash);

    List<ShortUrl> findAllByOrderByCreatedAtDescIdDesc();
}
