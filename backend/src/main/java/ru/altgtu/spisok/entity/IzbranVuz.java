package ru.altgtu.spisok.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Izbran_vuz")
public class IzbranVuz {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "Izbran_vuz_ID_IZbr_vuz_seq")
    @SequenceGenerator(name = "Izbran_vuz_ID_IZbr_vuz_seq", sequenceName = "Izbran_vuz_ID_IZbr_vuz_seq", allocationSize = 1)
    @Column(name = "ID_IZbr_vuz")
    private Integer id;

    @Column(name = "ID_User", nullable = false)
    private Integer userId;

    @Column(name = "ID_Vuz", nullable = false)
    private Integer vuzId;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Integer getVuzId() { return vuzId; }
    public void setVuzId(Integer vuzId) { this.vuzId = vuzId; }
}
