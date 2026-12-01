package com.apa.assessment.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateShortUrlRequest(
        @NotBlank(message = "must not be blank")
        @Size(max = 2048, message = "must be at most 2048 characters")
        String url) {
}
