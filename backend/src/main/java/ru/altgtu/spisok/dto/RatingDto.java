package ru.altgtu.spisok.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RatingDto {
    private Integer rank;
    private String vuzName;
    private BigDecimal score;
    private String lastYearRank;
    private Integer educationRank;
    private Integer demandRank;
    private Integer scienceRank;
}