package ru.altgtu.spisok.controller;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.altgtu.spisok.dto.OptionDto;
import ru.altgtu.spisok.dto.QuestionDto;
import ru.altgtu.spisok.dto.SphereDto;
import ru.altgtu.spisok.dto.TestDto;
import ru.altgtu.spisok.entity.Otvet;
import ru.altgtu.spisok.entity.ProfTest;
import ru.altgtu.spisok.entity.Vopros;
import ru.altgtu.spisok.repository.OtvetRepository;
import ru.altgtu.spisok.repository.ProfTestRepository;
import ru.altgtu.spisok.repository.SphereRepository;
import ru.altgtu.spisok.repository.VoprosRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class TestController {

    private final VoprosRepository voprosRepository;
    private final SphereRepository sphereRepository;
    private final ProfTestRepository profTestRepository;
    private final OtvetRepository otvetRepository;

    @GetMapping("/{testId}")
    public TestDto getTest(@PathVariable Integer testId) {
        ProfTest test = profTestRepository.findById(testId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Тест не найден"));

        List<Vopros> voprosy = voprosRepository.findByTestIdOrderByIdAsc(testId);

        List<QuestionDto> questions = voprosy.stream().map(v -> {
            QuestionDto q = new QuestionDto();
            q.setId(v.getId());
            q.setQuestion(v.getTextVoprosa());
            q.setOptions(v.getOtvety().stream().map(o -> {
                OptionDto dto = new OptionDto();
                dto.setId(o.getId());
                dto.setText(o.getTextOtveta());
                dto.setSphereId(o.getSphereId());
                return dto;
            }).toList());
            return q;
        }).toList();

        TestDto dto = new TestDto();
        dto.setTestId(test.getId());
        dto.setOpisanie(test.getOpisanie());
        dto.setQuestions(questions);
        dto.setSpheres(sphereRepository.findAll().stream().map(s -> {
            SphereDto sd = new SphereDto();
            sd.setId(s.getId());
            sd.setName(s.getName());
            return sd;
        }).toList());

        return dto;
    }

    @GetMapping
    public List<Map<String, Object>> getTests() {
        return profTestRepository.findAll().stream().map(t -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", t.getId());
            m.put("opisanie", t.getOpisanie());
            return m;
        }).toList();
    }

    // Список вопросов одного теста (для админ-списка)
    @GetMapping("/{testId}/questions")
    public List<Map<String, Object>> getQuestionsForAdmin(@PathVariable Integer testId) {
        return voprosRepository.findByTestIdOrderByIdAsc(testId).stream().map(v -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", v.getId());
            m.put("question", v.getTextVoprosa());
            m.put("optionsCount", v.getOtvety().size());
            return m;
        }).toList();
    }

    @PostMapping("/{testId}/questions")
    @Transactional
    public Map<String, Object> createQuestion(@PathVariable Integer testId,
                                              @RequestBody Map<String, Object> body) {
        Vopros v = new Vopros();
        v.setId(voprosRepository.findNextId());
        v.setTestId(testId);
        v.setTextVoprosa(String.valueOf(body.get("question")));
        v = voprosRepository.save(v);

        Map<String, Object> m = new HashMap<>();
        m.put("id", v.getId());
        m.put("question", v.getTextVoprosa());
        m.put("options", List.of());
        return m;
    }

    @GetMapping("/questions/{id}")
    public ResponseEntity<?> getQuestion(@PathVariable Integer id) {
        return voprosRepository.findById(id)
                .<ResponseEntity<?>>map(v -> ResponseEntity.ok(Map.of("id", v.getId(), "question", v.getTextVoprosa())))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/questions/{id}")
    @Transactional
    public ResponseEntity<?> updateQuestion(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        Vopros v = voprosRepository.findById(id).orElse(null);
        if (v == null) return ResponseEntity.notFound().build();
        if (body.get("question") != null) v.setTextVoprosa(String.valueOf(body.get("question")));
        voprosRepository.save(v);
        return ResponseEntity.ok(Map.of("id", v.getId(), "question", v.getTextVoprosa()));
    }

    @DeleteMapping("/questions/{id}")
    @Transactional
    public ResponseEntity<?> deleteQuestion(@PathVariable Integer id) {
        if (!voprosRepository.existsById(id)) return ResponseEntity.notFound().build();
        otvetRepository.deleteByVoprosId(id);
        voprosRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Удалено"));
    }

    // Ответы вопроса: полная замена списка
    @GetMapping("/questions/{id}/options")
    public ResponseEntity<?> getQuestionOptions(@PathVariable Integer id) {
        Vopros v = voprosRepository.findById(id).orElse(null);
        if (v == null) return ResponseEntity.notFound().build();

        List<Map<String, Object>> options = otvetRepository.findByVoprosId(id).stream().map(o -> {
            Map<String, Object> om = new HashMap<>();
            om.put("id", o.getId());
            om.put("text", o.getTextOtveta());
            om.put("sphereId", o.getSphereId());
            return om;
        }).toList();

        Map<String, Object> m = new HashMap<>();
        m.put("id", v.getId());
        m.put("question", v.getTextVoprosa());
        m.put("options", options);
        return ResponseEntity.ok(m);
    }

    @PutMapping("/questions/{id}/options")
    @Transactional
    public ResponseEntity<?> saveOptions(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        Vopros v = voprosRepository.findById(id).orElse(null);
        if (v == null) return ResponseEntity.notFound().build();

        otvetRepository.deleteByVoprosId(id);
        Object optionsObj = body.get("options");
        if (optionsObj != null) {
            for (Object raw : (List<?>) optionsObj) {
                @SuppressWarnings("unchecked")
                Map<String, Object> om = (Map<String, Object>) raw;
                if (om.get("text") == null || om.get("sphereId") == null) continue;

                Otvet o = new Otvet();
                o.setId(otvetRepository.findNextId());
                o.setTextOtveta(String.valueOf(om.get("text")));
                o.setVoprosId(id);
                o.setSphereId(Integer.valueOf(String.valueOf(om.get("sphereId"))));
                otvetRepository.save(o);
            }
        }
        return ResponseEntity.ok(Map.of("message", "Сохранено"));
    }
}