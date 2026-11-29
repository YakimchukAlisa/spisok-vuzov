package ru.altgtu.spisok.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import ru.altgtu.spisok.entity.Result;
import ru.altgtu.spisok.repository.ResultRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/results")
public class ResultController {

    @Autowired
    private ResultRepository resultRepo;

    // Сохранить результат
    @PostMapping
    public Map<String, Object> saveResult(@RequestBody Map<String, Object> body) {
        Result r = new Result();
        r.setUserId(((Number) body.get("userId")).intValue());
        r.setTestId(((Number) body.get("testId")).intValue());
        r.setSfery((String) body.get("sfery"));
        r.setDataProhozhdenia(LocalDateTime.now());
        resultRepo.save(r);
        return Map.of("status", "ok", "id", r.getId());
    }

    // Результаты пользователя — для личного кабинета
    @GetMapping("/{userId}")
    public List<Result> getUserResults(@PathVariable Integer userId) {
        return resultRepo.findByUserIdOrderByDataProhozhdeniaDesc(userId);
    }
}
