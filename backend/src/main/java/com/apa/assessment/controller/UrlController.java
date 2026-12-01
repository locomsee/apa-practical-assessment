package com.apa.assessment.controller;

import java.net.URI;
import java.util.List;

import com.apa.assessment.dto.request.CreateShortUrlRequest;
import com.apa.assessment.dto.response.ShortUrlResponse;
import com.apa.assessment.service.ShortUrlService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UrlController {

    private final ShortUrlService service;

    public UrlController(ShortUrlService service) {
        this.service = service;
    }

    @PostMapping("/api/urls")
    public ResponseEntity<ShortUrlResponse> create(@Valid @RequestBody CreateShortUrlRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request.url()));
    }

    @GetMapping("/api/urls")
    public List<ShortUrlResponse> list() {
        return service.list();
    }

    // 302 (not 301) so browsers don't cache the redirect permanently.
    // The 7-char alphanumeric pattern keeps this clear of /api and /actuator.
    @GetMapping("/{code:[0-9A-Za-z]{7}}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        String target = service.resolve(code);
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, URI.create(target).toString())
                .build();
    }
}
