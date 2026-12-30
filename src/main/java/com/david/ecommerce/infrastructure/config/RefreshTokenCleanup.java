package com.david.ecommerce.infrastructure.config;

import com.david.ecommerce.domain.ports.in.security.SessionUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.concurrent.TimeUnit;

@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class RefreshTokenCleanup {
    private final SessionUseCase sessionService;

    // Also after every start: the server may be asleep at 4:00
    @Scheduled(initialDelay = 1, timeUnit = TimeUnit.MINUTES)
    @Scheduled(cron = "0 0 4 * * *", zone = "Europe/Madrid")
    public void deleteExpired() {
        sessionService.deleteExpired();
    }
}
