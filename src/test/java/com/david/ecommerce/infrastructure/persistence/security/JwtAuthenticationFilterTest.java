package com.david.ecommerce.infrastructure.persistence.security;

import com.david.ecommerce.application.service.security.JwtService;
import com.david.ecommerce.domain.model.users.Role;
import com.david.ecommerce.infrastructure.config.SecurityErrorHandler;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.users.UsersEntity;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.users.UsersJpaRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UsersJpaRepository repository;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain chain;

    @Mock
    private SecurityErrorHandler securityErrorHandler;

    @InjectMocks
    private JwtAuthenticationFilter filter;

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void header_null_ok() throws Exception {
        when(request.getHeader("Authorization")).thenReturn(null);

        filter.doFilterInternal(request, response, chain);

        verify(chain).doFilter(request, response);

        assertNull(
            SecurityContextHolder.getContext().getAuthentication()
        );
    }

    @Test
    void header_notBearer_ok() throws Exception {
        when(request.getHeader("Authorization"))
            .thenReturn("Basic token");

        filter.doFilterInternal(request, response, chain);

        verify(chain).doFilter(request, response);

        assertNull(
            SecurityContextHolder.getContext().getAuthentication()
        );
    }

    @Test
    void token_invalid_ok() throws Exception {
        when(request.getHeader("Authorization"))
            .thenReturn("Bearer token");

        when(jwtService.isValid("token"))
            .thenReturn(false);

        filter.doFilterInternal(request, response, chain);

        verify(jwtService).isValid("token");
        verify(chain).doFilter(request, response);

        assertNull(
            SecurityContextHolder.getContext().getAuthentication()
        );
    }

    @Test
    void user_notFound_error() throws Exception {
        UUID userId = UUID.randomUUID();

        when(request.getHeader("Authorization"))
            .thenReturn("Bearer token");

        when(jwtService.isValid("token"))
            .thenReturn(true);

        when(jwtService.extractUserId("token"))
            .thenReturn(userId);

        when(repository.findById(userId))
            .thenReturn(Optional.empty());

        filter.doFilterInternal(request, response, chain);

        verify(securityErrorHandler)
            .write(eq(response), eq(HttpStatus.UNAUTHORIZED), anyString(), eq(request));

        verify(chain, never())
            .doFilter(any(), any());

        assertNull(
            SecurityContextHolder.getContext().getAuthentication()
        );
    }

    @Test
    void authentication_ok() throws Exception {
        UUID userId = UUID.randomUUID();

        UsersEntity user = new UsersEntity();
        user.setId(userId);
        user.setRole(Role.CUSTOMER);

        when(request.getHeader("Authorization"))
            .thenReturn("Bearer token");

        when(jwtService.isValid("token"))
            .thenReturn(true);

        when(jwtService.extractUserId("token"))
            .thenReturn(userId);

        when(repository.findById(userId))
            .thenReturn(Optional.of(user));

        filter.doFilterInternal(request, response, chain);

        assertNotNull(
            SecurityContextHolder.getContext().getAuthentication()
        );

        assertEquals(
            user,
            SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal()
        );

        verify(chain).doFilter(request, response);
    }
}
