package ru.altgtu.spisok.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "Verification_code")
@Data
public class VerificationCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_Code")
    private Integer id;

    @Column(name = "Phone", nullable = false, length = 20)
    private String phone;

    @Column(name = "Code", nullable = false, length = 10)
    private String code;

    @Column(name = "Request_Id", length = 255)
    private String requestId;

    @Column(name = "Expires_At", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "Created_At", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}