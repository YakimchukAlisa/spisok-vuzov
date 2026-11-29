package ru.altgtu.spisok.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "Variant_otveta")
@Data
public class Otvet {
    @Id
    @Column(name = "ID_Otvet")
    private Integer id;

    @Column(name = "Text_otveta", nullable = false, columnDefinition = "TEXT")
    private String textOtveta;

    @Column(name = "ID_Vopros", nullable = false)
    private Integer voprosId;

    @Column(name = "ID_Sphere", nullable = false)
    private Integer sphereId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_Vopros", insertable = false, updatable = false)
    private Vopros vopros;
}