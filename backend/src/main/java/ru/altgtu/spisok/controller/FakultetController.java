package ru.altgtu.spisok.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.altgtu.spisok.dto.FakultetCardDto;
import ru.altgtu.spisok.entity.Fakultet;
import ru.altgtu.spisok.entity.Vuz;
import ru.altgtu.spisok.repository.FakultetRepository;
import ru.altgtu.spisok.repository.VuzRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class FakultetController {

    private final FakultetRepository fakultetRepository;
    private final VuzRepository vuzRepository;

    @GetMapping("/vuz/{vuzId}/fakultety")
    public List<FakultetCardDto> getFakultetyByVuz(@PathVariable Integer vuzId) {
        List<FakultetRepository.FakultetStatsProjection> projections =
                fakultetRepository.findFakultetStatsByVuzId(vuzId);

        return projections.stream().map(p -> {
            FakultetCardDto dto = new FakultetCardDto();
            dto.setId(p.getId());
            dto.setShortName(p.getShortName());
            dto.setFullName(p.getFullName());
            dto.setDescription(p.getDescription());
            dto.setImageUrl(p.getImageUrl());

            FakultetCardDto.Stats bachelor = new FakultetCardDto.Stats();
            bachelor.setDirections(p.getBachelorDirections());
            bachelor.setBudgetPlaces(p.getBachelorBudgetPlaces());
            bachelor.setPaidPlaces(p.getBachelorPaidPlaces());
            bachelor.setMinPrice(p.getBachelorMinPrice());
            dto.setBachelor(bachelor);

            FakultetCardDto.Stats master = new FakultetCardDto.Stats();
            master.setDirections(p.getMasterDirections());
            master.setBudgetPlaces(p.getMasterBudgetPlaces());
            master.setPaidPlaces(p.getMasterPaidPlaces());
            master.setMinPrice(p.getMasterMinPrice());
            dto.setMaster(master);

            return dto;
        }).toList();
    }


    @GetMapping("/fakultet/{id}")
    public ResponseEntity<?> getOne(@PathVariable Integer id) {
        return fakultetRepository.findById(id)
                .<ResponseEntity<?>>map(f -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", f.getId());
                    m.put("name", f.getName());
                    m.put("shortName", f.getShortName());
                    m.put("description", f.getDescription());
                    m.put("logoUrl", f.getLogoUrl());
                    return ResponseEntity.ok(m);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/vuz/{vuzId}/fakultety")
    public ResponseEntity<?> create(@PathVariable Integer vuzId, @RequestBody Fakultet body) {
        Vuz vuz = vuzRepository.findById(vuzId).orElse(null);
        if (vuz == null) return ResponseEntity.notFound().build();

        body.setId(null);
        body.setVuz(vuz);
        return ResponseEntity.ok(fakultetRepository.save(body));
    }

    @PutMapping("/fakultet/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody Fakultet body) {
        Fakultet f = fakultetRepository.findById(id).orElse(null);
        if (f == null) return ResponseEntity.notFound().build();

        if (body.getName() != null) f.setName(body.getName());
        if (body.getShortName() != null) f.setShortName(body.getShortName());
        if (body.getDescription() != null) f.setDescription(body.getDescription());
        if (body.getLogoUrl() != null) f.setLogoUrl(body.getLogoUrl());
        return ResponseEntity.ok(fakultetRepository.save(f));
    }

    @DeleteMapping("/fakultet/{id}")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        if (!fakultetRepository.existsById(id)) return ResponseEntity.notFound().build();
        fakultetRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Удалено"));
    }


}