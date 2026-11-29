package ru.altgtu.spisok.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "Profession")
@Data
public class Profession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_Profession")
    private Integer id;

    @Column(name = "Name", nullable = false, length = 100)
    private String name;

    @Column(name = "Description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "Suitable_For_Text", nullable = false, columnDefinition = "TEXT")
    private String suitableForText;

    @ManyToMany(mappedBy = "professions")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<Napravlenie> napravleniya = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "Sphere_profession",
            joinColumns = @JoinColumn(name = "ID_Profession"),
            inverseJoinColumns = @JoinColumn(name = "ID_Sphere")
    )
    private Set<Sphere> spheres = new HashSet<>();

    public Set<Sphere> getSpheres() { return spheres; }
    public void setSpheres(Set<Sphere> spheres) { this.spheres = spheres; }

}