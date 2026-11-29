package ru.altgtu.spisok.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.altgtu.spisok.dto.RatingDto;
import ru.altgtu.spisok.entity.VuzRating;
import ru.altgtu.spisok.repository.VuzRatingRepository;
import ru.altgtu.spisok.services.RatingUpdaterService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ratings")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class RatingController {

    private final VuzRatingRepository repository;
    private final RatingUpdaterService updater;

    // Получить топ RAEX за год
    @GetMapping("/raex")
    public List<RatingDto> getRaex(@RequestParam(defaultValue = "2026") Integer year) {
        return repository.findBySourceAndYearOrderByRankAsc("RAEX", year)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // Найти рейтинг для конкретного вуза (по части названия)
    @GetMapping("/raex/search")
    public List<RatingDto> searchByName(@RequestParam String name,
                                        @RequestParam(defaultValue = "2026") Integer year) {
        return repository.findByVuzNameContainingIgnoreCaseAndSource(name, "RAEX")
                .stream()
                .filter(r -> r.getYear().equals(year))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // Ручной запуск обновления (для демонстрации преподу)
    @PostMapping("/raex/refresh")
    public String refresh() {
        int count = updater.updateRaexNow();
        return "Обновлено строк: " + count;
    }

    private RatingDto toDto(VuzRating r) {
        RatingDto dto = new RatingDto();
        dto.setRank(r.getRank());
        dto.setVuzName(r.getVuzName());
        dto.setScore(r.getScore());
        dto.setLastYearRank(r.getLastYearRank());
        dto.setEducationRank(r.getEducationRank());
        dto.setDemandRank(r.getDemandRank());
        dto.setScienceRank(r.getScienceRank());
        return dto;
    }

    @GetMapping("/mrate")
    public List<RatingDto> getMRate(
            @RequestParam(defaultValue = "consolidated") String category,
            @RequestParam(defaultValue = "2026") Integer year) {
        return repository
                .findBySourceAndYearAndCategoryOrderByRankAsc("M-RATE", year, category)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @PostMapping("/mrate/refresh")
    public String refreshMRate() {
        int count = updater.updateMRateNow();
        return "M-RATE обновлён, строк: " + count;
    }
}