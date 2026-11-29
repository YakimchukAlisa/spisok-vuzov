package ru.altgtu.spisok.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Izbran_fak")
public class IzbranFak {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "Izbran_fak_ID_Izbr_fak_seq")
    @SequenceGenerator(name = "Izbran_fak_ID_Izbr_fak_seq", sequenceName = "Izbran_fak_ID_Izbr_fak_seq", allocationSize = 1)
    @Column(name = "ID_Izbr_fak")
    private Integer id;

    @Column(name = "ID_User", nullable = false)
    private Integer userId;

    @Column(name = "ID_Fakultet", nullable = false)
    private Integer fakultetId;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Integer getFakultetId() { return fakultetId; }
    public void setFakultetId(Integer fakultetId) { this.fakultetId = fakultetId; }
}
