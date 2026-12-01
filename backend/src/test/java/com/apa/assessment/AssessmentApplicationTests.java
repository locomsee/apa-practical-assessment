package com.apa.assessment;

import com.apa.assessment.repository.ShortUrlRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@ActiveProfiles("test")
class AssessmentApplicationTests {

    // The "test" profile switches off DB auto-configuration so this runs without MySQL.
    @MockitoBean
    private ShortUrlRepository shortUrlRepository;

    @Test
    void contextLoads() {
    }
}
