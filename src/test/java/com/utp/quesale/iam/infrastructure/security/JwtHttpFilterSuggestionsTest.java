package com.utp.quesale.iam.infrastructure.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class JwtHttpFilterSuggestionsTest {
    @Test
    @DisplayName("En sugerencias sin sesión el filtro deja pasar y oculta el X-Student-Id que mande el cliente")
    void hidesSpoofedStudentHeader() throws Exception {
        JwtHttpFilter filter = new JwtHttpFilter(mock(JwtService.class), true);
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/suggestions");
        request.addHeader("X-Student-Id", "7");
        MockFilterChain chain = new MockFilterChain();
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, chain);

        assertEquals(200, response.getStatus());
        assertNull(((jakarta.servlet.http.HttpServletRequest) chain.getRequest()).getHeader("X-Student-Id"));
        assertFalse(((jakarta.servlet.http.HttpServletRequest) chain.getRequest()).getHeaders("X-Student-Id").hasMoreElements());
    }
}
