package ru.altgtu.spisok.controller;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.altgtu.spisok.dto.SphereDto;
import ru.altgtu.spisok.entity.Sphere;
import ru.altgtu.spisok.repository.NapravlenieRepository;
import ru.altgtu.spisok.repository.SphereRepository;
import ru.altgtu.spisok.dto.ProfessionDto;
import ru.altgtu.spisok.repository.ProfessionRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/spheres")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class SphereController {

    private final SphereRepository sphereRepository;
    private final ProfessionRepository professionRepository;
    private final NapravlenieRepository napravlenieRepository;

    @GetMapping("/with-counts")
    public List<Map<String, Object>> getWithCounts() {
        return sphereRepository.findAllWithCounts().stream().map(p -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", p.getId());
            item.put("name", p.getName());
            item.put("opisanie", p.getOpisanie());
            item.put("logoUrl", p.getLogoUrl());
            item.put("count", p.getCnt() != null ? p.getCnt() : 0L);          // специальности
            item.put("profCount", p.getProfCnt() != null ? p.getProfCnt() : 0L); // профессии
            return item;
        }).toList();
    }

    @GetMapping
    public List<SphereDto> getAll() {
        return sphereRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    public SphereDto getById(@PathVariable Integer id) {
        Sphere s = sphereRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Сфера не найдена: " + id));
        return toDto(s);
    }

    @GetMapping("/{sphereId}/professions")
    public List<ProfessionDto> getProfessionsBySphere(@PathVariable Integer sphereId) {
        Sphere sphere = sphereRepository.findById(sphereId).orElse(null);
        if (sphere == null) {
            throw new RuntimeException("Сфера не найдена: " + sphereId);
        }

        return professionRepository.findProfessionsBySphereIdWithCounts(sphereId).stream()
                .map(p -> {
                    ProfessionDto dto = new ProfessionDto();
                    dto.setId(p.getId());
                    dto.setName(p.getName());
                    dto.setDescription(p.getDescription());
                    dto.setSpecialtyCount(p.getSpecCount() != null ? p.getSpecCount() : 0L);
                    dto.setSphereIds(List.of(sphereId));
                    dto.setSphereNames(List.of(sphere.getName()));
                    return dto;
                })
                .toList();
    }


    private SphereDto toDto(Sphere s) {
        SphereDto dto = new SphereDto();
        dto.setId(s.getId());
        dto.setName(s.getName());
        dto.setOpisanie(s.getOpisanie());
        dto.setLogoUrl(s.getLogoUrl());
        return dto;
    }

    @PostMapping
    public Sphere create(@RequestBody Sphere body) {
        body.setId(null); // ID всегда генерирует база, а не Date.now() на фронте
        return sphereRepository.save(body);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody Sphere body) {
        Sphere s = sphereRepository.findById(id).orElse(null);
        if (s == null) return ResponseEntity.notFound().build();

        if (body.getName() != null) s.setName(body.getName());
        if (body.getOpisanie() != null) s.setOpisanie(body.getOpisanie());
        if (body.getLogoUrl() != null) s.setLogoUrl(body.getLogoUrl());
        return ResponseEntity.ok(sphereRepository.save(s));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        if (!sphereRepository.existsById(id)) return ResponseEntity.notFound().build();

        // Сфера, привязанная к направлениям, удаляться не должна
        if (!napravlenieRepository.findBySphereId(id).isEmpty()) {
            return ResponseEntity.status(409).body(Map.of(
                    "message", "Нельзя удалить сферу: она используется в направлениях"));
        }
        sphereRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Удалено"));
    }


}