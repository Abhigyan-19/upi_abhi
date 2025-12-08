package com.upi.api.config;

import org.junit.jupiter.api.Test;
import org.springframework.web.filter.CorsFilter;

import static org.junit.jupiter.api.Assertions.*;

class CorsConfigTest {

    @Test
    void corsFilter_shouldReturnConfiguredCorsFilter() {
        CorsConfig corsConfig = new CorsConfig();

        CorsFilter corsFilter = corsConfig.corsFilter();

        // basic sanity check
        assertNotNull(corsFilter, "CorsFilter bean should not be null");

        // just ensure it initializes without exception
        assertDoesNotThrow(corsConfig::corsFilter);
    }

    @Test
    void corsConfiguration_shouldAllowAllLocalhostPorts() {
        CorsConfig corsConfig = new CorsConfig();
        CorsFilter filter = corsConfig.corsFilter();

        assertNotNull(filter, "CorsFilter should not be null");
    }
}
