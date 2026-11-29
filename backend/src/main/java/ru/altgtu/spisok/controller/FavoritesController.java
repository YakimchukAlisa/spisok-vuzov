package ru.altgtu.spisok.controller;
import java.util.HashSet;
import java.util.Set;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ru.altgtu.spisok.entity.IzbranFak;
import ru.altgtu.spisok.entity.IzbranProfile;
import ru.altgtu.spisok.entity.IzbranVuz;
import ru.altgtu.spisok.repository.IzbranFakRepo;
import ru.altgtu.spisok.repository.IzbranProfileRepo;
import ru.altgtu.spisok.repository.IzbranVuzRepo;
import ru.altgtu.spisok.repository.VuzRepository;
import ru.altgtu.spisok.repository.FakultetRepository;
import ru.altgtu.spisok.repository.ProfileRepository;
import ru.altgtu.spisok.entity.Napravlenie;
import ru.altgtu.spisok.repository.NapravlenieRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
public class FavoritesController {

    private final IzbranVuzRepo izbranVuzRepo;
    private final IzbranFakRepo izbranFakRepo;
    private final IzbranProfileRepo izbranProfileRepo;
    private final VuzRepository vuzRepo;
    private final FakultetRepository fakultetRepo;
    private final ProfileRepository profileRepo;
    private final NapravlenieRepository napravlenieRepository;

    public FavoritesController(IzbranVuzRepo izbranVuzRepo,
                               IzbranFakRepo izbranFakRepo,
                               IzbranProfileRepo izbranProfileRepo,
                               VuzRepository vuzRepo,
                               FakultetRepository fakultetRepo,
                               ProfileRepository profileRepo,
                               NapravlenieRepository napravlenieRepository) {
        this.izbranVuzRepo = izbranVuzRepo;
        this.izbranFakRepo = izbranFakRepo;
        this.izbranProfileRepo = izbranProfileRepo;
        this.vuzRepo = vuzRepo;
        this.fakultetRepo = fakultetRepo;
        this.profileRepo = profileRepo;
        this.napravlenieRepository = napravlenieRepository;
    }


    // ---------- Вузы ----------

    @GetMapping("/vuz/{userId}")
    public List<Map<String, Object>> getFavVuz(@PathVariable Integer userId) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (IzbranVuz fav : izbranVuzRepo.findByUserId(userId)) {
            vuzRepo.findById(fav.getVuzId()).ifPresent(v -> {
                Map<String, Object> m = new HashMap<>();
                m.put("id", v.getId());
                m.put("vuzId", v.getId());
                m.put("name", v.getAbbreviatura() != null ? v.getAbbreviatura() : "");
                m.put("fullName", v.getName() != null ? v.getName() : "");
                m.put("description", v.getOpisanie() != null ? v.getOpisanie() : "");
                m.put("imageUrl", v.getImageUrl() != null ? v.getImageUrl()
                        : (v.getLogoUrl() != null ? v.getLogoUrl() : ""));
                m.put("logoUrl", v.getLogoUrl() != null ? v.getLogoUrl() : "");

                m.put("site", v.getSite() != null ? v.getSite() : "");

                // Статистика — та же проекция, что в getSpecialtyByKod
                VuzRepository.VuzDtoProjection d = vuzRepo.findVuzDetailsById(v.getId());
                if (d != null) {
                    m.put("budget", Map.of(
                            "places", d.getBudgetPlaces() != null ? d.getBudgetPlaces() : 0,
                            "minScore", d.getBudgetMinScore() != null ? d.getBudgetMinScore() : 0
                    ));
                    m.put("paid", Map.of(
                            "places", d.getPaidPlaces() != null ? d.getPaidPlaces() : 0,
                            "minScore", d.getPaidMinScore() != null ? d.getPaidMinScore() : 0,
                            "minPrice", d.getPaidMinPrice() != null ? d.getPaidMinPrice() : 0
                    ));
                }
                result.add(m);
            });
        }
        return result;
    }

    @PostMapping("/vuz")
    public Map<String, String> addFavVuz(@RequestParam Integer userId,
                                         @RequestParam Integer vuzId) {
        if (izbranVuzRepo.findByUserIdAndVuzId(userId, vuzId).isEmpty()) {
            IzbranVuz f = new IzbranVuz();
            f.setUserId(userId);
            f.setVuzId(vuzId);
            izbranVuzRepo.save(f);
        }
        return Map.of("status", "ok");
    }

    @DeleteMapping("/vuz")
    @Transactional
    public Map<String, String> deleteFavVuz(@RequestParam Integer userId,
                                            @RequestParam Integer vuzId) {
        izbranVuzRepo.deleteByUserIdAndVuzId(userId, vuzId);
        return Map.of("status", "ok");
    }

    // ---------- Факультеты ----------

    @GetMapping("/fak/{userId}")
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getFavFak(@PathVariable Integer userId) {
        List<Integer> ids = izbranFakRepo.findByUserId(userId).stream()
                .map(IzbranFak::getFakultetId).toList();

        Map<Integer, FakultetRepository.FakultetStatsProjection> statsById = new HashMap<>();
        if (!ids.isEmpty()) {
            for (var s : fakultetRepo.findFavoritesFakStats(ids)) {
                statsById.put(s.getId(), s);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (IzbranFak fav : izbranFakRepo.findByUserId(userId)) {
            fakultetRepo.findById(fav.getFakultetId()).ifPresent(f -> {
                Map<String, Object> m = new HashMap<>();
                m.put("id", f.getId());
                m.put("fakId", f.getId());
                m.put("shortName", f.getShortName() != null ? f.getShortName() : "");
                m.put("fullName", f.getName() != null ? f.getName() : "");
                m.put("description", f.getDescription() != null ? f.getDescription() : "");
                m.put("imageUrl", f.getLogoUrl() != null ? f.getLogoUrl() : "");
                if (f.getVuz() != null) {
                    m.put("vuzId", f.getVuz().getId());
                    m.put("vuzName", f.getVuz().getName() != null ? f.getVuz().getName() : "");
                }

                var s = statsById.get(f.getId());
                m.put("bachelor", Map.of(
                        "directions",   s != null && s.getBachelorDirections()   != null ? s.getBachelorDirections().intValue()   : 0,
                        "budgetPlaces", s != null && s.getBachelorBudgetPlaces() != null ? s.getBachelorBudgetPlaces().intValue() : 0,
                        "paidPlaces",   s != null && s.getBachelorPaidPlaces()   != null ? s.getBachelorPaidPlaces().intValue()   : 0,
                        "minPrice",     s != null && s.getBachelorMinPrice()     != null ? s.getBachelorMinPrice()                : 0
                ));
                m.put("master", Map.of(
                        "directions",   s != null && s.getMasterDirections()   != null ? s.getMasterDirections().intValue()   : 0,
                        "budgetPlaces", s != null && s.getMasterBudgetPlaces() != null ? s.getMasterBudgetPlaces().intValue() : 0,
                        "paidPlaces",   s != null && s.getMasterPaidPlaces()   != null ? s.getMasterPaidPlaces().intValue()   : 0,
                        "minPrice",     s != null && s.getMasterMinPrice()     != null ? s.getMasterMinPrice()                : 0
                ));

                result.add(m);
            });
        }
        return result;
    }

    @PostMapping("/fak")
    public Map<String, String> addFavFak(@RequestParam Integer userId,
                                         @RequestParam Integer fakId) {
        if (izbranFakRepo.findByUserIdAndFakultetId(userId, fakId).isEmpty()) {
            IzbranFak f = new IzbranFak();
            f.setUserId(userId);
            f.setFakultetId(fakId);
            izbranFakRepo.save(f);
        }
        return Map.of("status", "ok");
    }

    @DeleteMapping("/fak")
    @Transactional
    public Map<String, String> deleteFavFak(@RequestParam Integer userId,
                                            @RequestParam Integer fakId) {
        izbranFakRepo.deleteByUserIdAndFakultetId(userId, fakId);
        return Map.of("status", "ok");
    }

    // ---------- Специальности (в избранном хранятся профили) ----------

    @GetMapping("/naprav/{userId}")
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getFavNaprav(@PathVariable Integer userId) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (IzbranProfile fav : izbranProfileRepo.findByUserId(userId)) {
            profileRepo.findById(fav.getProfileId()).ifPresent(p -> {
                Map<String, Object> m = new HashMap<>();
                m.put("id", p.getId());
                m.put("napravId", p.getId());
                m.put("name", p.getName() != null ? p.getName() : "");

                if (p.getNapravlenie() != null) {
                    Napravlenie n = p.getNapravlenie();
                    m.put("code", n.getKod() != null ? n.getKod() : "");
                    m.put("code_name", n.getName() != null ? n.getName() : "");
                    m.put("description", n.getOpisanie() != null ? n.getOpisanie() : "");

                    // Статистика по формам обучения направления — как в NapravlenieController
                    profileRepo.findProfilesStatsByNapravlenieId(n.getId()).stream()
                            .filter(s -> s.getProfileId().equals(p.getId()))
                            .findFirst()
                            .ifPresent(s -> {
                                m.put("forma", s.getForma());
                                m.put("uroven", s.getUroven());
                                m.put("srokObuchMes", s.getSrokObuchMes() != null ? s.getSrokObuchMes() : 0);
                                m.put("budgetPlaces", s.getBudgetPlaces() != null ? s.getBudgetPlaces().intValue() : 0);
                                m.put("budgetMinScore", s.getBudgetMinScore() != null ? s.getBudgetMinScore() : 0);
                                m.put("paidPlaces", s.getPaidPlaces() != null ? s.getPaidPlaces().intValue() : 0);
                                m.put("paidMinScore", s.getPaidMinScore() != null ? s.getPaidMinScore() : 0);
                                m.put("paidMinPrice", s.getPaidMinPrice() != null ? s.getPaidMinPrice() : 0);
                            });

                    // Экзамены по коду направления
                    if (n.getKod() != null) {
                        m.put("exams", napravlenieRepository.findExamsByKod(n.getKod()));
                    }
                }

                // Факультет и вуз — из общей проекции, как в getProfileDetails
                ProfileRepository.ProfileStatsProjection raw =
                        profileRepo.findProfileWithStatsById(p.getId());
                if (raw != null) {
                    m.put("fakultetId", raw.getFacultyId());
                    m.put("fakultetName", raw.getFakultetName());
                    m.put("fakultetLogo", raw.getFakultetLogo());
                    m.put("vuzId", raw.getVuzId());
                    m.put("vuzName", raw.getVuzName());
                }

                result.add(m);
            });
        }
        return result;
    }

    @PostMapping("/naprav")
    public Map<String, String> addFavNaprav(@RequestParam Integer userId,
                                            @RequestParam Integer napravId) {
        if (izbranProfileRepo.findByUserIdAndProfileId(userId, napravId).isEmpty()) {
            IzbranProfile f = new IzbranProfile();
            f.setUserId(userId);
            f.setProfileId(napravId);
            izbranProfileRepo.save(f);
        }
        return Map.of("status", "ok");
    }

    @DeleteMapping("/naprav")
    @Transactional
    public Map<String, String> deleteFavNaprav(@RequestParam Integer userId,
                                               @RequestParam Integer napravId) {
        izbranProfileRepo.deleteByUserIdAndProfileId(userId, napravId);
        return Map.of("status", "ok");
    }


}
