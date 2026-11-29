package ru.altgtu.spisok.controller;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.altgtu.spisok.dto.VuzDto;
import ru.altgtu.spisok.entity.*;
import ru.altgtu.spisok.repository.*;
import ru.altgtu.spisok.dto.VuzCardDto;

import java.util.List;
import ru.altgtu.spisok.dto.VuzCardDto;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/vuz")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class VuzController {
    private final VuzVozmRepository vuzVozmRepository;
    private final VuzRepository vuzRepository;
    private final GorodRepository gorodRepository;
    private final VuzRatingRepository vuzRatingRepository;
    private final PostInfoRepository postInfoRepository;
    private final DopVozmRepository dopVozmRepository;
    @GetMapping
    public List<VuzDto> getAll() {
        return vuzRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    public VuzRepository.VuzDtoProjection getById(@PathVariable Integer id) {
        VuzRepository.VuzDtoProjection vuzDetails = vuzRepository.findVuzDetailsById(id);
        if (vuzDetails == null) {
            throw new RuntimeException("Вуз не найден: " + id);
        }
        return vuzDetails;
    }

    private VuzDto toDto(Vuz vuz) {
        VuzDto dto = new VuzDto();
        dto.setId(vuz.getId());
        dto.setName(vuz.getName());
        dto.setAbbreviatura(vuz.getAbbreviatura());
        dto.setOpisanie(vuz.getOpisanie());
        dto.setAdress(vuz.getAdress());
        dto.setSite(vuz.getSite());
        dto.setEmail(vuz.getEmail());
        dto.setPhone(vuz.getPhone());
        dto.setVkUrl(vuz.getVkUrl());
        dto.setTelegramUrl(vuz.getTelegramUrl());
        dto.setMaxUrl(vuz.getMaxUrl());
        dto.setImageUrl(vuz.getImageUrl());
        if (vuz.getGorod() != null) {
            dto.setGorod(vuz.getGorod().getName());
        }
        return dto;
    }

    // Эндпоинт: получить доп. возможности для вуза
    @GetMapping("/{id}/vozmozhnosti")
    public List<String> getVozmozhnosti(@PathVariable Integer id) {
        return vuzVozmRepository.findByVuzId(id).stream()
                .map(vv -> vv.getDopVozm().getName()) // Достаем просто название
                .toList();
    }

    @GetMapping("/goroda")
    public List<String> getAllGoroda() {
        return gorodRepository.findAll().stream()
                .map(Gorod::getName)
                .toList();
    }

    // Эндпоинт для главной страницы (список карточек)
    @GetMapping("/cards")
    public List<VuzCardDto> getVuzCards() {
        return vuzRepository.findAllVuzCards();
    }

    @GetMapping("/compare")
    public List<Map<String, Object>> getForCompare() {
        List<VuzCardDto> cards = vuzRepository.findAllVuzCards();

        return cards.stream().map(card -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", card.getId());
            m.put("name", card.getName());

            List<String> features = vuzVozmRepository.findByVuzId(card.getId()).stream()
                    .map(vv -> vv.getDopVozm().getName())
                    .toList();
            m.put("features", features);

            m.put("budget", Map.of("places", card.getBudgetPlaces() != null ? card.getBudgetPlaces() : 0));
            m.put("paid", Map.of(
                    "places", card.getPaidPlaces() != null ? card.getPaidPlaces() : 0,
                    "minPrice", card.getPaidMinPrice() != null ? card.getPaidMinPrice() : 0
            ));
            return m;
        }).collect(Collectors.toList());
    }


    @GetMapping("/ratings")
    public List<Map<String, Object>> getRatings(@RequestParam(required = false) List<Integer> vuzIds) {
        List<VuzRating> ratings = (vuzIds == null || vuzIds.isEmpty())
                ? vuzRatingRepository.findAll()
                : vuzRatingRepository.findByVuzIdIn(vuzIds);

        return ratings.stream().map(r -> {
            Map<String, Object> m = new HashMap<>();
            m.put("vuzId", r.getVuz() != null ? r.getVuz().getId() : null);
            m.put("source", r.getSource());
            m.put("category", r.getCategory());
            m.put("year", r.getYear());
            m.put("month", r.getMonth());
            m.put("vuzName", r.getVuzName());
            m.put("rank", r.getRank());
            m.put("score", r.getScore());
            m.put("lastYearRank", r.getLastYearRank());
            m.put("educationRank", r.getEducationRank());
            m.put("demandRank", r.getDemandRank());
            m.put("scienceRank", r.getScienceRank());
            return m;
        }).toList();
    }

    @GetMapping("/passing-scores")
    public List<Map<String, Object>> getAvgPassingScores(@RequestParam List<Integer> vuzIds) {
        if (vuzIds == null || vuzIds.isEmpty()) return List.of();

        String ids = vuzIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        return vuzRepository.findAvgPassingScores(ids).stream()
                .<Map<String, Object>>map(p -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("vuzId", p.getVuzId());
                    m.put("avgBudget", p.getAvgBudget());
                    m.put("avgPaid", p.getAvgPaid());
                    return m;
                })
                .toList();
    }

    @GetMapping("/directions-count")
    public List<Map<String, Object>> getDirectionsCount(@RequestParam List<Integer> vuzIds) {
        if (vuzIds == null || vuzIds.isEmpty()) return List.of();

        String ids = vuzIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        return vuzRepository.findDirectionsCounts(ids).stream()
                .<Map<String, Object>>map(c -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("vuzId", c.getVuzId());
                    m.put("directionsCount", c.getDirectionsCount());
                    return m;
                })
                .toList();
    }

    @GetMapping("/admin-list")
    public Iterable<Vuz> adminList() {
        return vuzRepository.findAll();
    }

    @GetMapping("/admin-list/{id}")
    public ResponseEntity<?> adminGetOne(@PathVariable Integer id) {
        Vuz vuz = vuzRepository.findById(id).orElse(null);
        if (vuz == null) return ResponseEntity.notFound().build();

        Map<String, Object> m = new HashMap<>();
        m.put("id", vuz.getId());
        m.put("name", vuz.getName());
        m.put("abbreviatura", vuz.getAbbreviatura());
        m.put("opisanie", vuz.getOpisanie());
        m.put("adress", vuz.getAdress());
        m.put("site", vuz.getSite());
        m.put("email", vuz.getEmail());
        m.put("phone", vuz.getPhone());
        m.put("vkUrl", vuz.getVkUrl());
        m.put("telegramUrl", vuz.getTelegramUrl());
        m.put("maxUrl", vuz.getMaxUrl());
        m.put("imageUrl", vuz.getImageUrl());
        if (vuz.getGorod() != null) {
            m.put("gorod", Map.of("name", vuz.getGorod().getName()));
        }

        m.put("vozm", vuzVozmRepository.findByVuzId(id).stream()
                .map(vv -> Map.of("id", vv.getDopVozm().getId(), "name", vv.getDopVozm().getName()))
                .toList());

        return ResponseEntity.ok(m);
    }


    @SuppressWarnings("unchecked")
    private void saveVozmLinks(Vuz vuz, Object vozmIdsObj) {
        if (vozmIdsObj == null) return; // поле не прислали — связи не трогаем
        vuzVozmRepository.deleteByVuzId(vuz.getId());
        if (vozmIdsObj instanceof List<?> ids) {
            for (Object raw : ids) {
                DopVozm dv = dopVozmRepository.findById(Integer.valueOf(String.valueOf(raw))).orElse(null);
                if (dv == null) continue;
                VuzVozm vv = new VuzVozm();
                vv.setVuz(vuz);
                vv.setDopVozm(dv);
                vuzVozmRepository.save(vv);
            }
        }
    }

    private Gorod resolveGorod(String cityName) {
        return gorodRepository.findByName(cityName)
                .orElseGet(() -> {
                    Gorod g = new Gorod();
                    g.setName(cityName);
                    return gorodRepository.save(g);
                });
    }

    @PostMapping("/admin-list")
    @Transactional
    public Vuz adminCreate(@RequestBody Map<String, Object> body) {
        Vuz vuz = new Vuz();
        applyFields(vuz, body);
        if (body.get("gorod") instanceof Map<?, ?> gorodMap
                && gorodMap.get("name") != null) {
            vuz.setGorod(resolveGorod(String.valueOf(gorodMap.get("name"))));
        }
        Vuz saved = vuzRepository.save(vuz); // после save у вуза есть ID
        saveVozmLinks(saved, body.get("vozmIds"));
        return saved;
    }

    @PutMapping("/admin-list/{id}")
    @Transactional
    public ResponseEntity<?> adminUpdate(@PathVariable Integer id,
                                         @RequestBody Map<String, Object> body) {
        Vuz vuz = vuzRepository.findById(id).orElse(null);
        if (vuz == null) return ResponseEntity.notFound().build();

        applyFields(vuz, body);
        if (body.get("gorod") instanceof Map<?, ?> gorodMap
                && gorodMap.get("name") != null) {
            vuz.setGorod(resolveGorod(String.valueOf(gorodMap.get("name"))));
        }
        vuzRepository.save(vuz);
        saveVozmLinks(vuz, body.get("vozmIds"));
        return ResponseEntity.ok(vuz);
    }

    private void applyFields(Vuz vuz, Map<String, Object> body) {
        if (body.get("name") != null) vuz.setName((String) body.get("name"));
        if (body.get("abbreviatura") != null) vuz.setAbbreviatura((String) body.get("abbreviatura"));
        if (body.get("opisanie") != null) vuz.setOpisanie((String) body.get("opisanie"));
        if (body.get("adress") != null) vuz.setAdress((String) body.get("adress"));
        if (body.get("site") != null) vuz.setSite((String) body.get("site"));
        if (body.get("email") != null) vuz.setEmail((String) body.get("email"));
        if (body.get("phone") != null) vuz.setPhone((String) body.get("phone"));
        if (body.get("vkUrl") != null) vuz.setVkUrl((String) body.get("vkUrl"));
        if (body.get("telegramUrl") != null) vuz.setTelegramUrl((String) body.get("telegramUrl"));
        if (body.get("maxUrl") != null) vuz.setMaxUrl((String) body.get("maxUrl"));
        if (body.get("imageUrl") != null) vuz.setImageUrl((String) body.get("imageUrl"));
    }


    @DeleteMapping("/admin-list/{id}")
    public ResponseEntity<?> adminDelete(@PathVariable Integer id) {
        if (!vuzRepository.existsById(id)) return ResponseEntity.notFound().build();
        vuzRepository.deleteById(id);
        return ResponseEntity.ok(java.util.Map.of("message", "Удалено"));
    }

    @PostMapping("/goroda")
    public Gorod createGorod(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        if (name == null || name.isBlank()) {
            throw new RuntimeException("Имя города не передано");
        }
        return gorodRepository.findByName(name)
                .orElseGet(() -> {
                    Gorod g = new Gorod();
                    g.setName(name);
                    return gorodRepository.save(g);
                });
    }

    @GetMapping("/vozm")
    public List<Map<String, Object>> getAllVozm() {
        return dopVozmRepository.findAll().stream().map(d -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", d.getId());
            m.put("name", d.getName());
            return m;
        }).toList();
    }

    @PutMapping("/universities/{id}/vozm")
    @Transactional
    public ResponseEntity<?> saveVozm(@PathVariable Integer id,
                                      @RequestBody Map<String, Object> body) {
        Vuz vuz = vuzRepository.findById(id).orElse(null);
        if (vuz == null) return ResponseEntity.notFound().build();

        vuzVozmRepository.deleteByVuzId(id);

        Object idsObj = body.get("vozmIds");
        if (idsObj instanceof List<?> ids) {
            for (Object raw : ids) {
                Integer vozId = Integer.valueOf(String.valueOf(raw));
                DopVozm dv = dopVozmRepository.findById(vozId).orElse(null);
                if (dv == null) continue;
                VuzVozm vv = new VuzVozm();
                vv.setVuz(vuz);
                vv.setDopVozm(dv);
                vuzVozmRepository.save(vv);   // ID сгенерирует IDENTITY, руками ничего не нужно
            }
        }
        return ResponseEntity.ok(Map.of("message", "Сохранено"));
    }



}
