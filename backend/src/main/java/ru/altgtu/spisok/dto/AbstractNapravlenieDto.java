package ru.altgtu.spisok.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;


@Data
public class AbstractNapravlenieDto {
    private Integer id;            // "якорный" id — MIN(ID_Napravlenie) из группы
    private String kod;            // 08.04.01
    private String name;           // Строительство
    private String opisanie;
    private Long vuzCount;         // сколько вузов предлагают это направление
    private String uroven;
    private Long professionCount;
    private List<Integer> sphereIds;
    private List<String> sphereNames;
    private List<String> levels = new ArrayList<>();
    private Long favCount;
    private List<String> exams;
    public Long getFavCount() { return favCount; }
    public void setFavCount(Long favCount) { this.favCount = favCount; }
}
