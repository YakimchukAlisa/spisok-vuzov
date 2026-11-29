package ru.altgtu.spisok.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "User")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_User")
    private Integer id;

    @Column(name = "Phone", nullable = false, unique = true, length = 20)
    private String phone;

    @Column(name = "Name", length = 100)
    private String name;

    @Column(name = "Email", length = 100)
    private String email;

    @Column(name = "Parol", length = 255)
    private String parol;

    @Column(name = "Role", nullable = false, length = 20)
    private String role = "USER";

}