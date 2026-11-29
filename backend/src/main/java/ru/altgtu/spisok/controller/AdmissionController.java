package ru.altgtu.spisok.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.*;
import ru.altgtu.spisok.dto.AdmissionResultRow;
import ru.altgtu.spisok.repository.NapravlenieRepository;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/napravlenie")
public class AdmissionController {

    private final NapravlenieRepository napravlenieRepository;

    public AdmissionController(NapravlenieRepository napravlenieRepository) {
        this.napravlenieRepository = napravlenieRepository;
    }

    @PostMapping("/{kod}/admission")
    public List<AdmissionResultRow> check(@PathVariable String kod,
                                          @RequestBody Map<String, Integer> scores) throws Exception {
        String json = new ObjectMapper().writeValueAsString(scores);
        return napravlenieRepository.checkAdmission(kod, json);
    }
}
