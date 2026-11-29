package ru.altgtu.spisok.dto;

import lombok.Data;

import java.util.List;

@Data
public class QuestionDto {
    private Integer id;
    private String question;
    private List<OptionDto> options;
}
