package edu.sst.filmfestivalsubmissionportal.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class GlobalExceptionHandlerTest {
    @Test
    void catchAllHidesTheCause() {
        var request = new MockHttpServletRequest("GET", "/api/profiles");
        var response = new GlobalExceptionHandler().catchAll(new IllegalStateException("secret detail"), request);

        assertEquals(500, response.getStatusCode().value());
        assertEquals("Internal server error", response.getBody().message());
        assertEquals("/api/profiles", response.getBody().path());
        assertEquals(Map.of(), response.getBody().errors());
    }
}
