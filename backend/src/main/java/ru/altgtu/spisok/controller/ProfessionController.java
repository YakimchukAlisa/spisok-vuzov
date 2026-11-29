package ru.altgtu.spisok.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.altgtu.spisok.dto.ProfessionDetailDto;
import ru.altgtu.spisok.entity.Napravlenie;
import ru.altgtu.spisok.entity.Profession;
import ru.altgtu.spisok.repository.NapravlenieRepository;
import ru.altgtu.spisok.repository.ProfessionRepository;
import ru.altgtu.spisok.repository.SphereRepository;
import ru.altgtu.spisok.entity.Sphere;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class ProfessionController {

    private final ProfessionRepository professionRepository;
    private final NapravlenieRepository napravlenieRepository;
    private final SphereRepository sphereRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping("/profession/{id}/napravleniya")
    public List<ProfessionRepository.NapravlenieShortProjection> getNapravleniyaForProfession(@PathVariable Integer id) {
        if (!professionRepository.existsById(id)) {
            throw new RuntimeException("Профессия не найдена");
        }
        return professionRepository.findNapravleniyaByProfessionId(id);
    }

    // Карточка профессии — один запрос к СУБД вместо пяти
    @GetMapping("/profession/{id}")
    public ProfessionDetailDto getProfessionDetails(@PathVariable Integer id) {
        var r = professionRepository.findProfessionDetails(id);
        if (r == null) {
            throw new RuntimeException("Профессия не найдена");
        }

        ProfessionDetailDto dto = new ProfessionDetailDto();
        dto.setId(r.getId());
        dto.setName(r.getName());
        dto.setDescription(r.getDescription());
        dto.setSuitableForText(r.getSuitableForText());
        dto.setSkills(parseStringList(r.getSkills()));
        dto.setSuitableFor(parseStringList(r.getSuitableFor()));
        dto.setSpecialtyCount(r.getSpecCount() != null ? r.getSpecCount() : 0L);
        dto.setSalaryLevels(parseSalaryLevels(r.getSalaryLevels()));

        return dto;
    }

    // Список профессий для админки — один запрос вместо 1 + N
    @GetMapping("/professions")
    public List<Map<String, Object>> getAllForAdmin() {
        return professionRepository.findProfessionsAdmin().stream().map(r -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", r.getId());
            m.put("name", r.getName());
            m.put("description", r.getDescription());
            m.put("specialtyCount", r.getSpecCount() != null ? r.getSpecCount() : 0L);
            return m;
        }).toList();
    }

    @GetMapping("/professions/{id}")
    public ResponseEntity<?> getOneForAdmin(@PathVariable Integer id) {
        return professionRepository.findById(id)
                .<ResponseEntity<?>>map(p -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", p.getId());
                    m.put("name", p.getName());
                    m.put("description", p.getDescription());
                    m.put("suitableForText", p.getSuitableForText());
                    m.put("skills", professionRepository.findSkillsByProfessionId(id));
                    m.put("suitableFor", professionRepository.findSuitableForByProfessionId(id));
                    m.put("salaryLevels", professionRepository.findSalaryLevelsByProfessionId(id));
                    m.put("sphereIds", p.getSpheres() != null
                            ? p.getSpheres().stream().map(Sphere::getId).toList()
                            : List.of());
                    m.put("directionIds", napravlenieRepository.findByProfessionIds(List.of(id)).stream()
                            .map(Napravlenie::getId)
                            .toList());

                    Long specCount = napravlenieRepository.countSpecialtiesByProfessionId(id);
                    m.put("specialtyCount", specCount != null ? specCount : 0L);
                    return ResponseEntity.ok(m);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/professions")
    public Profession create(@RequestBody Map<String, Object> body) {
        Profession p = new Profession();
        applyFields(p, body);
        return professionRepository.save(p);
    }

    @PutMapping("/professions/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        Profession p = professionRepository.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();
        applyFields(p, body);
        return ResponseEntity.ok(professionRepository.save(p));
    }

    private void applyFields(Profession p, Map<String, Object> body) {
        if (body.get("name") != null) p.setName(String.valueOf(body.get("name")));
        if (body.get("description") != null) p.setDescription(String.valueOf(body.get("description")));
        if (body.get("suitableForText") != null) p.setSuitableForText(String.valueOf(body.get("suitableForText")));

        if (body.get("sphereIds") != null) {
            List<Integer> sphereIds = ((List<?>) body.get("sphereIds")).stream()
                    .map(v -> Integer.valueOf(String.valueOf(v)))
                    .toList();
            p.setSpheres(new HashSet<>(sphereRepository.findAllById(sphereIds)));
        }

        if (body.get("directionIds") != null) {
            List<Integer> dirIds = ((List<?>) body.get("directionIds")).stream()
                    .map(v -> Integer.valueOf(String.valueOf(v)))
                    .toList();

            Set<Integer> wanted = new HashSet<>(dirIds);
            for (Napravlenie n : napravlenieRepository.findByProfessionIds(List.of(p.getId() != null ? p.getId() : -1))) {
                if (!wanted.contains(n.getId()) && n.getProfessions() != null) {
                    n.getProfessions().remove(p);
                    napravlenieRepository.save(n);
                }
            }
            for (Napravlenie n : napravlenieRepository.findAllById(dirIds)) {
                if (n.getProfessions() == null) n.setProfessions(new HashSet<>());
                n.getProfessions().add(p);
                napravlenieRepository.save(n);
            }
        }
    }

    @DeleteMapping("/professions/{id}")
    @Transactional
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        if (!professionRepository.existsById(id)) return ResponseEntity.notFound().build();

        if (!napravlenieRepository.findByProfessionIds(List.of(id)).isEmpty()) {
            return ResponseEntity.status(409).body(Map.of(
                    "message", "Нельзя удалить профессию: она привязана к направлениям"));
        }
        professionRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Удалено"));
    }

    // ---------- Вспомогательные парсеры jsonb-строк ----------

    private List<String> parseStringList(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return List.of();
        }
    }

    private List<ProfessionDetailDto.SalaryLevelDto> parseSalaryLevels(String json) {
        try {
            List<Map<String, Object>> raw = objectMapper.readValue(json,
                    new TypeReference<List<Map<String, Object>>>() {});
            return raw.stream().map(m -> {
                ProfessionDetailDto.SalaryLevelDto salaryDto = new ProfessionDetailDto.SalaryLevelDto();
                salaryDto.setLevel((String) m.get("level"));

                Integer start = m.get("start") != null ? ((Number) m.get("start")).intValue() : null;
                Integer end   = m.get("end")   != null ? ((Number) m.get("end")).intValue()   : null;

                String amountText;
                if (end != null) {
                    amountText = "От " + formatMoney(start) + " до " + formatMoney(end) + " рублей в месяц";
                } else {
                    amountText = "От " + formatMoney(start) + " рублей и выше в месяц";
                }
                salaryDto.setAmount(amountText);
                return salaryDto;
            }).toList();
        } catch (Exception e) {
            return List.of();
        }
    }

    private String formatMoney(Integer amount) {
        if (amount == null) return "0";
        return String.format("%,d", amount).replace(',', ' ');
    }
}
