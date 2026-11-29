package ru.altgtu.spisok.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Vopros")
@Data
public class Vopros {
    @Id
    @Column(name = "ID_Vopros")
    private Integer id;

    @Column(name = "Text_voprosa", nullable = false, columnDefinition = "TEXT")
    private String textVoprosa;

    @Column(name = "ID_test", nullable = false)
    private Integer testId;

    @OneToMany(mappedBy = "vopros", fetch = FetchType.EAGER)
    @OrderBy("id ASC")
    private List<Otvet> otvety = new ArrayList<>();
}