package com.apa.assessment.service;

import java.util.List;

import com.apa.assessment.dto.response.ShortUrlResponse;

public interface ShortUrlService {

    ShortUrlResponse create(String url);

    /** @return the original URL for the code; throws ResourceNotFoundException if unknown. */
    String resolve(String code);

    List<ShortUrlResponse> list();
}
