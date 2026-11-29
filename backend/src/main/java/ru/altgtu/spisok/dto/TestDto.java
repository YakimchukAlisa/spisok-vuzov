package ru.altgtu.spisok.dto;

import lombok.Data;
import java.util.List;

@Data
public class TestDto {
    private Integer testId;
    private String opisanie;
    private List<QuestionDto> questions;
    private List<SphereDto> spheres;
}