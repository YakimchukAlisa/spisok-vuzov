package ru.altgtu.spisok.dto;

import lombok.Data;

import java.util.List;

@Data
public class ProfessionDetailDto {
    private Integer id;
    private String name;
    private String description;
    private String suitableForText;
    private List<String> skills;
    private List<String> suitableFor;
    private Long specialtyCount;
    private Long vuzCount;
    private List<SalaryLevelDto> salaryLevels;

    @Data
    public static class SalaryLevelDto {
        private String level;
        private String amount;
    }
}

