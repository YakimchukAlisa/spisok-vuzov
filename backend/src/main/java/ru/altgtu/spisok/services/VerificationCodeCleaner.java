package ru.altgtu.spisok.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.altgtu.spisok.repository.VerificationCodeRepository;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class VerificationCodeCleaner {

    private final VerificationCodeRepository repository;

    @Scheduled(fixedRate = 3_600_000) // раз в час
    public void cleanExpired() {
        int deleted = repository.deleteExpired(LocalDateTime.now());
        if (deleted > 0) {
            System.out.println("Удалено просроченных кодов: " + deleted);
        }
    }
}