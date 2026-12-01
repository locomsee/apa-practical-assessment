package com.apa.assessment.mapper;

import com.apa.assessment.dto.response.ShortUrlResponse;
import com.apa.assessment.entity.ShortUrl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ShortUrlMapper {

    private final String baseUrl;

    public ShortUrlMapper(@Value("${app.base-url}") String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public ShortUrlResponse toResponse(ShortUrl entity) {
        return new ShortUrlResponse(
                entity.getShortenedUrl(),
                baseUrl + "/" + entity.getShortenedUrl(),
                entity.getOriginalUrl(),
                entity.getCreatedAt());
    }
}
