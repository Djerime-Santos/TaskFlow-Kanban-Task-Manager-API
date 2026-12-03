package com.gestor.tarefas.gestor.de.tarefas.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import org.springframework.security.core.AuthenticationException;
import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final Clock clock;
    public CustomAuthenticationEntryPoint(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void commence(HttpServletRequest req, HttpServletResponse res,
                         AuthenticationException authException) throws IOException {
        res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);

        Map<String, Object> errorDetails = Map.of(
                "timestamp", LocalDateTime.now(clock).toString(),
                "status", 401,
                "error", "Unauthorized",
                "message", "Full authentication is required to access this resource",
                "path", req.getRequestURI());
        new ObjectMapper().writeValue(res.getOutputStream(), errorDetails);
    }
}
