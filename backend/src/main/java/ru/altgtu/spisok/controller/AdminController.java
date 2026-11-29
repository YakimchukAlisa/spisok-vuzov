package ru.altgtu.spisok.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.altgtu.spisok.services.RatingUpdaterService;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final RatingUpdaterService ratingUpdaterService;

    @GetMapping("/link-ratings")
    public String linkRatings() {
        int linked = ratingUpdaterService.linkAll();
        return "Связано рейтингов: " + linked;
    }
}
