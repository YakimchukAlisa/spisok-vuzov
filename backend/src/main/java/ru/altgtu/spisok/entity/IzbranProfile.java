package ru.altgtu.spisok.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "Izbran_profile")
@Data
public class IzbranProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_Izbr_prof")
    private Integer id;

    @Column(name = "ID_User")
    private Integer userId;

    @Column(name = "ID_Profile")
    private Integer profileId;
}

