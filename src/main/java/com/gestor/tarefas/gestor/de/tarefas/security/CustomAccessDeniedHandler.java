package com.gestor.tarefas.gestor.de.tarefas.security;

import tools.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.security.access.AccessDeniedException;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;

@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private final Clock clock;

    public CustomAccessDeniedHandler(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void handle(HttpServletRequest req, HttpServletResponse res,
                       AccessDeniedException accessDeniedHandler) throws IOException {
        res.setStatus(HttpServletResponse.SC_FORBIDDEN);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);

        Map<String, Object> errorDetails = Map.of(
                "timestamp", LocalDateTime.now(clock).toString(),
                "status", 403,
                "error", "Forbidden",
                "message", "Access Denied: You do not have the required role to access this resource.",
                "path", req.getRequestURI());
        new ObjectMapper().writeValue(res.getOutputStream(), errorDetails);
    }
}
