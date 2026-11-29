package ru.altgtu.spisok.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Result")
public class Result {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_Result")
    private Integer id;

    @Column(name = "ID_Test")
    private Integer testId;

    @Column(name = "ID_User")
    private Integer userId;

    @Column(name = "Sfery")
    private String sfery;

    @Column(name = "Data_Prohozhdenia")
    private LocalDateTime dataProhozhdenia;

    // --- Геттеры и сеттеры ---

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getTestId() {
        return testId;
    }

    public void setTestId(Integer testId) {
        this.testId = testId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getSfery() {
        return sfery;
    }

    public void setSfery(String sfery) {
        this.sfery = sfery;
    }

    public LocalDateTime getDataProhozhdenia() {
        return dataProhozhdenia;
    }

    public void setDataProhozhdenia(LocalDateTime dataProhozhdenia) {
        this.dataProhozhdenia = dataProhozhdenia;
    }
}
