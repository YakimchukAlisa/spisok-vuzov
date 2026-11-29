package ru.altgtu.spisok.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import ru.altgtu.spisok.entity.VerificationCode;

import java.time.LocalDateTime;

public interface VerificationCodeRepository extends JpaRepository<VerificationCode, Integer> {

    /**
     * Последний код для номера — используется при проверке кода.
     * Spring Data сам сгенерирует:
     * SELECT * FROM "Verification_code" WHERE "Phone" = ? ORDER BY "ID_Code" DESC LIMIT 1
     */
    VerificationCode findTopByPhoneOrderByIdDesc(String phone);

    /**
     * Удаление просроченных кодов — вызывается из планировщика очистки.
     * Возвращает количество удалённых записей.
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM VerificationCode v WHERE v.expiresAt < :now")
    int deleteExpired(@Param("now") LocalDateTime now);
    /**
     * Удаление всех кодов для номера — пригодится, если нужно
     * сбросить все сессии верификации для конкретного телефона.
     */
    @Modifying
    @Transactional
    void deleteAllByPhone(String phone);

    /**
     * Проверка, есть ли активный (непросроченный) код для номера.
     * Полезно, чтобы не спамить Telegram повторными отправками.
     */
    @Query("""
        SELECT COUNT(v) > 0
        FROM VerificationCode v
        WHERE v.phone = :phone AND v.expiresAt > :now
        """)
    boolean existsActiveByPhone(@Param("phone") String phone,
                                @Param("now") LocalDateTime now);
}