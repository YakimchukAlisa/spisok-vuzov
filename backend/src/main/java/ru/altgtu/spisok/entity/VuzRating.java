package ru.altgtu.spisok.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Vuz_rating")
@Data
public class VuzRating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_Rating")
    private Integer id;

    @Column(name = "Source", nullable = false, length = 50)
    private String source;

    @Column(name = "Category", nullable = false, length = 30)
    private String category = "consolidated";

    @Column(name = "Year", nullable = false)
    private Integer year;

    @Column(name = "Month")
    private Integer month;   // для M-RATE

    @Column(name = "Vuz_Name", nullable = false, length = 255)
    private String vuzName;

    @Column(name = "Rank", nullable = false)
    private Integer rank;

    @Column(name = "Score", precision = 10, scale = 4)
    private BigDecimal score;

    @Column(name = "Last_Year_Rank", length = 10)
    private String lastYearRank;

    @Column(name = "Education_Rank")
    private Integer educationRank;

    @Column(name = "Demand_Rank")
    private Integer demandRank;

    @Column(name = "Science_Rank")
    private Integer scienceRank;

    @Column(name = "Updated_At", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_Vuz")
    private Vuz vuz;

}