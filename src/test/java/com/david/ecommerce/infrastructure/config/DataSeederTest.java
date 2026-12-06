package com.david.ecommerce.infrastructure.config;

import com.david.ecommerce.domain.model.users.Role;
import com.david.ecommerce.domain.ports.in.security.AuthUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataSeederTest {

    @Mock
    private AuthUseCase authService;

    private void run(SeedProperties properties) {
        new DataSeeder(authService, properties).run(null);
    }

    @Test
    void run_withAdminCredentials_createsAdmin() {
        run(new SeedProperties("admin@email.com", "password", false, null));

        verify(authService).createUserIfMissing("admin@email.com", "password", Role.ADMIN, "Admin", "Admin");
    }

    @Test
    void run_demoUsersEnabled_createsDemoCustomers() {
        run(new SeedProperties(null, null, true, "demo-pass"));

        verify(authService, times(DataSeeder.DEMO_USERS))
            .createUserIfMissing(any(), eq("demo-pass"), eq(Role.CUSTOMER), eq("Demo"), any());
        verify(authService).createUserIfMissing("user1@demo.local", "demo-pass", Role.CUSTOMER, "Demo", "User1");
    }

    @Test
    void run_adminAlreadyExists_createsNothing() {
        when(authService.adminExists()).thenReturn(true);

        run(new SeedProperties("admin@email.com", "password", true, "demo-pass"));

        verify(authService).adminExists();
        verifyNoMoreInteractions(authService);
    }

    @Test
    void run_nothingConfigured_doesNothing() {
        run(new SeedProperties("", "", false, ""));

        verifyNoInteractions(authService);
    }

    @Test
    void run_demoUsersEnabledWithoutPassword_doesNothing() {
        run(new SeedProperties(null, null, true, ""));

        verifyNoInteractions(authService);
    }
}
