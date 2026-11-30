package ru.altgtu.spisok.controller;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.altgtu.spisok.dto.*;
import ru.altgtu.spisok.entity.*;
import ru.altgtu.spisok.repository.*;
import org.springframework.http.ResponseEntity;
import ru.altgtu.spisok.repository.ProfessionRepository;
import ru.altgtu.spisok.repository.FormObuchRepository;
import ru.altgtu.spisok.repository.UrObrazRepository;
import ru.altgtu.spisok.repository.ExamRepository;
import ru.altgtu.spisok.repository.OsnovPriemaRepository;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;
import java.util.Comparator;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class NapravlenieController {

    // Реальные названия основ приёма из справочника Osnov_priema
    private static final String OSNOV_BUDGET = "Бюджетная основа";
    private static final String OSNOV_PAID = "Полное возмещение затрат";
    private final ProfileFileRepository profileFileRepository;
    private final SphereRepository sphereRepository;

    private final NapravlenieRepository napravlenieRepository;
    private final ProfileRepository profileRepository;
    private final IspitaniaRepository ispitaniaRepository;
    private final TrebExamRepository trebExamRepository;
    private final PostInfoRepository postInfoRepository;
    private final ProfessionRepository professionRepository;
    private final VuzRepository vuzRepository;
    private final FakultetRepository fakultetRepository;
    private final FormObuchRepository formObuchRepository;
    private final UrObrazRepository urObrazRepository;
    private final ExamRepository examRepository;
    private final OsnovPriemaRepository osnovPriemaRepository;


    // 1. Получить все направления для конкретного вуза (со статистикой)
    //    4 запроса к БД вместо сотен
    @GetMapping("/vuz/{vuzId}/napravleniya")
    public List<NapravlenieDto> getNapravleniyaByVuz(@PathVariable Integer vuzId) {
        // 1. Направления с общей статистикой
        List<NapravlenieRepository.NapravlenieStatsProjection> napravleniya =
                napravlenieRepository.findNapravleniyaWithStatsByVuzId(vuzId);

        // 2. Экзамены (ЕГЭ) — один запрос, группируем по ID направления
        Map<Integer, List<String>> examsByNapravlenie = napravlenieRepository.findExamsByVuzId(vuzId).stream()
                .collect(Collectors.groupingBy(
                        NapravlenieRepository.NapravlenieExamProjection::getNapravlenieId,
                        Collectors.mapping(NapravlenieRepository.NapravlenieExamProjection::getExamName, Collectors.toList())
                ));

        // 3. Профили со статистикой — один запрос, группируем по ID направления
        Map<Integer, List<NapravlenieDto.ProfileStats>> profilesByNapravlenie =
                napravlenieRepository.findProfileStatsByVuzId(vuzId).stream()
                        .collect(Collectors.groupingBy(
                                NapravlenieRepository.ProfileStatsForVuzProjection::getNapravlenieId,
                                Collectors.mapping(this::toProfileStats, Collectors.toList())
                        ));

        Map<Integer, List<Integer>> spheresByNapravlenie =
                napravlenieRepository.findSpheresByVuzId(vuzId).stream()
                        .collect(Collectors.groupingBy(
                                NapravlenieRepository.NapravlenieSphereProjection::getNapravlenieId,
                                Collectors.mapping(NapravlenieRepository.NapravlenieSphereProjection::getSphereId, Collectors.toList())
                        ));

        // 4. Собираем DTO из мап без дополнительных запросов
        return napravleniya.stream()
                .map(p -> {
                    NapravlenieDto dto = new NapravlenieDto();
                    dto.setId(p.getId());
                    dto.setKod(p.getKod());
                    dto.setName(p.getName());
                    dto.setOpisanie(p.getOpisanie());
                    dto.setFakultetId(p.getFakultetId());
                    dto.setFakultet(p.getFakultet());
                    dto.setExams(examsByNapravlenie.getOrDefault(p.getId(), List.of()));
                    dto.setProfiles(profilesByNapravlenie.getOrDefault(p.getId(), List.of()));
                    dto.setSphereIds(spheresByNapravlenie.getOrDefault(p.getId(), List.of()));
                    return dto;
                })
                .collect(Collectors.toList());
    }

    // Преобразование проекции профиля в DTO
    private NapravlenieDto.ProfileStats toProfileStats(NapravlenieRepository.ProfileStatsForVuzProjection proj) {
        NapravlenieDto.ProfileStats ps = new NapravlenieDto.ProfileStats();
        ps.setId(proj.getProfileId());
        ps.setName(proj.getProfileName());
        ps.setForma(proj.getForma());
        ps.setSrokObuchMes(proj.getSrokObuchMes() != null ? proj.getSrokObuchMes() : 0);
        ps.setBudgetPlaces(proj.getBudgetPlaces());
        ps.setBudgetMinScore(proj.getBudgetMinScore());
        ps.setPaidPlaces(proj.getPaidPlaces());
        ps.setPaidMinScore(proj.getPaidMinScore());
        ps.setPaidMinPrice(proj.getPaidMinPrice());
        ps.setUroven(proj.getUroven());
        return ps;
    }

    private List<AbstractNapravlenieDto> buildSimilar(Napravlenie current) {
        return napravlenieRepository.findSimilar(current.getId()).stream()
                .map(row -> {
                    AbstractNapravlenieDto dto = new AbstractNapravlenieDto();
                    dto.setId(row.getId());
                    dto.setKod(row.getKod());
                    dto.setName(row.getName());
                    dto.setOpisanie(row.getOpisanie());
                    dto.setVuzCount(row.getVuzCount());
                    String levels = row.getLevels();
                    dto.setProfessionCount(row.getProfessionCount());
                    dto.setLevels(levels != null && !levels.isBlank()
                            ? List.of(levels.split(",\\s*"))
                            : List.of());

                    return dto;
                })
                .toList();

    }

    @GetMapping("/napravlenie/popular")
    public List<AbstractNapravlenieDto> getPopularSpecialties() {
        return napravlenieRepository.findPopular().stream()
                .map(row -> {
                    AbstractNapravlenieDto dto = new AbstractNapravlenieDto();
                    dto.setId(row.getId());
                    dto.setKod(row.getKod());
                    dto.setName(row.getName());
                    dto.setOpisanie(row.getOpisanie());
                    dto.setVuzCount(row.getVuzCount());
                    dto.setProfessionCount(row.getProfessionCount());
                    dto.setFavCount(row.getFavCount());
                    String levels = row.getLevels();
                    dto.setLevels(levels != null && !levels.isBlank()
                            ? List.of(levels.split(",\\s*"))
                            : List.of());
                    return dto;
                })
                .toList();
    }


    // Общий маппинг направления в «короткий» DTO (с уровнем и счётчиками)
    // Используется в similar — эндпоинте и агрегате профиля
    private AbstractNapravlenieDto toAbstractNapravlenieDto(Napravlenie n) {
        AbstractNapravlenieDto dto = new AbstractNapravlenieDto();
        dto.setId(n.getId());
        dto.setKod(n.getKod());
        dto.setName(n.getName());
        dto.setOpisanie(n.getOpisanie());
        dto.setVuzCount(napravlenieRepository.countVuzesByKod(n.getKod()));
        dto.setProfessionCount(professionRepository.countProfessionsBySphereAndKod(n.getKod()));
        // Уровни образования — по профилям направления, через функцию СУБД
        dto.setUroven(String.join(", ", napravlenieRepository.findLevelsByKod(n.getKod())));

        // Собираем все сферы
        if (n.getSpheres() != null) {
            dto.setSphereIds(n.getSpheres().stream().map(Sphere::getId).toList());
            dto.setSphereNames(n.getSpheres().stream().map(Sphere::getName).toList());
        }
        return dto;
    }

    // 2. Получить все профили для конкретного направления
    @GetMapping("/napravlenie/{id}/profili")
    public List<ProfileDto> getProfiliByNapravlenie(@PathVariable Integer id) {
        return profileRepository.findByNapravlenieId(id).stream()
                .map(this::toProfileDto)
                .toList();
    }

    private ProfileDto toProfileDto(Profile p) {
        ProfileDto dto = new ProfileDto();
        dto.setId(p.getId());
        dto.setName(p.getName());
        dto.setSrokObuchMes(p.getSrokObuchMes());
        if (p.getFormObuch() != null) {
            dto.setForma(p.getFormObuch().getName());
        }
        if (p.getUrObraz() != null) {
            dto.setUroven(p.getUrObraz().getName());
        }
        return dto;
    }

    // Эндпоинт: получить информацию о поступлении для профиля
    @GetMapping("/profil/{id}/post_info")
    public List<PostInfoDto> getPostInfo(@PathVariable Integer id) {
        return postInfoRepository.findByProfileId(id).stream()
                .map(this::toPostInfoDto)
                .toList();
    }

    private PostInfoDto toPostInfoDto(PostInfo pi) {
        PostInfoDto dto = new PostInfoDto();
        dto.setId(pi.getId());
        dto.setKolMest(pi.getKolMest());
        dto.setStoimost(pi.getStoimost());
        dto.setProhodnoi(pi.getProhodnoi());
        dto.setGod(pi.getGod());
        if (pi.getOsnovPriema() != null) {
            dto.setOsnovanie(pi.getOsnovPriema().getName());
        }
        return dto;
    }

    // Эндпоинт: получить предметы для конкретного Post_info
    @GetMapping("/post_info/{id}/exams")
    public List<TrebExamDto> getExamsForPostInfo(@PathVariable Integer id) {
        List<Ispitania> ispitaniaList = ispitaniaRepository.findByPostInfoId(id);

        return ispitaniaList.stream()
                .flatMap(isp -> trebExamRepository.findByIspitaniaId(isp.getId()).stream())
                .filter(te -> te.getFormaSdachi() != null && te.getFormaSdachi().contains("ЕГЭ"))
                .map(this::toTrebExamDto)
                .toList();
    }

    @GetMapping("/exams/ege")
    public List<String> getUniqueEgeExams() {
        return trebExamRepository.findUniqueEgeExams();
    }


    private TrebExamDto toTrebExamDto(TrebExam te) {
        TrebExamDto dto = new TrebExamDto();
        dto.setMinBall(te.getMinBall());
        dto.setForma(te.getFormaSdachi());
        if (te.getExam() != null) {
            dto.setExamName(te.getExam().getName());
        }
        return dto;
    }

    @GetMapping("/napravleniya")
    public List<String> getAllNapravleniya() {
        return napravlenieRepository.findAll().stream()
                .map(Napravlenie::getName)
                .distinct()
                .toList();
    }

    @GetMapping("/napravleniya/by-sphere/{sphereId}")
    public List<AbstractNapravlenieDto> getNapravleniyaBySphere(@PathVariable Integer sphereId) {
        return napravlenieRepository.findAbstractBySphereId(sphereId).stream()
                .map(p -> {
                    AbstractNapravlenieDto dto = new AbstractNapravlenieDto();
                    dto.setId(p.getId());
                    dto.setKod(p.getKod());
                    dto.setName(p.getName());
                    dto.setOpisanie(p.getOpisanie());
                    dto.setVuzCount(p.getVuzCount() != null ? p.getVuzCount() : 0L);
                    dto.setUroven(p.getUroven());
                    dto.setExams(napravlenieRepository.findExamsByKod(p.getKod()));

                    dto.setProfessionCount(
                            professionRepository.countProfessionsBySphereAndKod(p.getKod())
                    );
                    return dto;
                })
                .toList();
    }

    private NapravlenieDto toNapravlenieDto(Napravlenie n) {
        NapravlenieDto dto = new NapravlenieDto();
        dto.setId(n.getId());
        dto.setKod(n.getKod());
        dto.setName(n.getName());
        dto.setOpisanie(n.getOpisanie());
        if (n.getFakultet() != null) {
            dto.setFakultetId(n.getFakultet().getId());
            dto.setFakultet(n.getFakultet().getName());
        }
        dto.setSphereIds(n.getSpheres().stream().map(Sphere::getId).toList());
        dto.setExams(List.of());
        dto.setProfiles(List.of());
        return dto;
    }

    @GetMapping("/napravlenie/{kod}")
    public Map<String, Object> getSpecialtyByKod(@PathVariable String kod) {
        List<Napravlenie> napravleniya = napravlenieRepository.findByKod(kod);
        if (napravleniya.isEmpty()) throw new RuntimeException("Специальность не найдена");

        Napravlenie first = napravleniya.get(0);
        Map<Integer, Map<String, Object>> uniqueVuzes = new HashMap<>();

        for (Napravlenie n : napravleniya) {
            if (n.getFakultet() != null && n.getFakultet().getVuz() != null) {
                Vuz v = n.getFakultet().getVuz();

                // Если вуз еще не добавлен в список
                if (!uniqueVuzes.containsKey(v.getId())) {

                    VuzRepository.VuzDtoProjection vuzDetails = vuzRepository.findVuzDetailsById(v.getId());
                    Map<String, Object> vuzMap = new HashMap<>();

                    if (vuzDetails != null) {
                        vuzMap.put("id", vuzDetails.getId());
                        vuzMap.put("name", vuzDetails.getName());
                        vuzMap.put("abbreviatura", vuzDetails.getAbbreviatura());
                        vuzMap.put("logoUrl", vuzDetails.getLogoUrl());
                        vuzMap.put("imageUrl", vuzDetails.getImageUrl());

                        // Упаковываем плоские поля VuzDto в структуру, которую ждет VuzCard
                        vuzMap.put("budget", Map.of(
                                "places", vuzDetails.getBudgetPlaces() != null ? vuzDetails.getBudgetPlaces() : 0,
                                "minScore", vuzDetails.getBudgetMinScore() != null ? vuzDetails.getBudgetMinScore() : 0
                        ));

                        vuzMap.put("paid", Map.of(
                                "places", vuzDetails.getPaidPlaces() != null ? vuzDetails.getPaidPlaces() : 0,
                                "minScore", vuzDetails.getPaidMinScore() != null ? vuzDetails.getPaidMinScore() : 0,
                                "minPrice", vuzDetails.getPaidMinPrice() != null ? vuzDetails.getPaidMinPrice() : 0
                        ));
                    } else {
                        // Если по какой-то причине статистика не нашлась
                        vuzMap.put("id", v.getId());
                        vuzMap.put("name", v.getName());
                        vuzMap.put("budget", Map.of("places", 0, "minScore", 0));
                        vuzMap.put("paid", Map.of("places", 0, "minScore", 0, "minPrice", 0));
                    }

                    uniqueVuzes.put(v.getId(), vuzMap);
                }
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("kod", first.getKod());
        response.put("name", first.getName());
        response.put("opisanie", first.getOpisanie());
        response.put("vuzes", uniqueVuzes.values());
        response.put("exams", napravlenieRepository.findExamsByKod(kod));

        return response;
    }

    // Похожие специальности — эндпоинт (используется отдельно от профиля)
    @GetMapping("/napravlenie/{kod}/similar")
    public List<AbstractNapravlenieDto> getSimilarSpecialties(@PathVariable String kod) {
        List<Napravlenie> currentList = napravlenieRepository.findByKod(kod);
        if (currentList.isEmpty()) return List.of();
        return buildSimilar(currentList.get(0));
    }

    @GetMapping("/napravlenie/{kod}/professions")
    public List<ProfessionDto> getProfessionsByNapravlenie(@PathVariable String kod) {
        return professionRepository.findProfessionsByNapravlenie(kod).stream()
                .map(p -> {
                    ProfessionDto dto = new ProfessionDto();
                    dto.setId(p.getId());
                    dto.setName(p.getName());
                    dto.setDescription(p.getDescription());
                    dto.setSpecialtyCount(napravlenieRepository.countSpecialtiesByProfessionId(p.getId()));
                    return dto;
                })
                .toList();
    }

    @GetMapping("/profil/{id}")
    public Map<String, Object> getProfileDetails(@PathVariable Integer id) {
        // Находим текущий профиль
        Profile currentProfile = profileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Профиль не найден"));
        String currentProfileName = currentProfile.getName();

        Integer napravlenieId = currentProfile.getNapravlenie().getId();
        List<Profile> allProfiles = profileRepository.findByNapravlenieId(napravlenieId);

        // ID всех профилей направления с таким же названием — это и есть «все формы одного профиля»
        Set<Integer> sameNameProfileIds = allProfiles.stream()
                .filter(p -> currentProfileName.equals(p.getName()))
                .map(Profile::getId)
                .collect(Collectors.toSet());

        List<Map<String, Object>> formsStats = profileRepository
                .findProfilesStatsByNapravlenieId(napravlenieId).stream()
                .filter(s -> s.getProfileId() != null && sameNameProfileIds.contains(s.getProfileId()))
                // стабильный порядок форм: сортируем до map, пока s — ещё проекция
                .sorted(Comparator.comparing(
                        s -> s.getForma() != null ? s.getForma() : ""))
                .map(s -> {
                    Map<String, Object> formInfo = new HashMap<>();
                    formInfo.put("profileId", s.getProfileId());
                    formInfo.put("forma", s.getForma() != null ? s.getForma() : "");
                    formInfo.put("uroven", s.getUroven() != null ? s.getUroven() : "");
                    formInfo.put("srokObuchMes", s.getSrokObuchMes() != null ? s.getSrokObuchMes() : 0);
                    formInfo.put("budgetPlaces", s.getBudgetPlaces() != null ? s.getBudgetPlaces().intValue() : 0);
                    formInfo.put("budgetMinScore", s.getBudgetMinScore() != null ? s.getBudgetMinScore() : 0);
                    formInfo.put("paidPlaces", s.getPaidPlaces() != null ? s.getPaidPlaces().intValue() : 0);
                    formInfo.put("paidMinScore", s.getPaidMinScore() != null ? s.getPaidMinScore() : 0);
                    formInfo.put("paidMinPrice", s.getPaidMinPrice() != null ? s.getPaidMinPrice() : 0);
                    return formInfo;
                })
                .toList();

        // Базовая информация о профиле
        ProfileRepository.ProfileStatsProjection rawData = profileRepository.findProfileWithStatsById(id);
        Map<String, Object> result = new HashMap<>();

        result.put("id", rawData.getId());
        result.put("name", rawData.getName());
        result.put("napravlenieName", rawData.getNapravlenieName());
        result.put("kod", rawData.getKod());
        result.put("opisanie", rawData.getOpisanie());
        result.put("fakultetName", rawData.getFakultetName());
        result.put("fakultetLogo", rawData.getFakultetLogo());
        result.put("vuzName", rawData.getVuzName());
        result.put("vuzId", rawData.getVuzId());
        result.put("facultyId", rawData.getFacultyId());

        // Массив всех форм обучения
        result.put("forms", formsStats);

        // Файлы профилей
        List<Map<String, String>> files = new ArrayList<>();
        for (Profile p : allProfiles) {
            List<Map<String, String>> profileFiles = profileFileRepository.findByProfileId(p.getId()).stream()
                    .map(f -> Map.of(
                            "name", f.getName(),
                            "url", f.getFileUrl()
                    ))
                    .toList();
            files.addAll(profileFiles);
        }

        // Убираем дубликаты (если один и тот же файл привязан к очной и заочной форме, он выведется один раз)
        List<Map<String, String>> uniqueFiles = files.stream()
                .distinct()
                .toList();

        result.put("files", uniqueFiles);

        String kod = rawData.getKod();

        // Профессии направления — через функцию СУБД (проекция id/name/description)
        List<ProfessionDto> professions = professionRepository.findProfessionsByNapravlenie(kod).stream()
                .map(p -> {
                    ProfessionDto dto = new ProfessionDto();
                    dto.setId(p.getId());
                    dto.setName(p.getName());
                    dto.setDescription(p.getDescription());
                    dto.setSpecialtyCount(napravlenieRepository.countSpecialtiesByProfessionId(p.getId()));
                    return dto;
                })
                .toList();
        result.put("professions", professions);

        // Похожие специальности
        List<Napravlenie> currentList = napravlenieRepository.findByKod(kod);
        result.put("similar",
                currentList.isEmpty() ? List.of() : buildSimilar(currentList.get(0)));

        // Экзамены с флагом обязательности — функция СУБД
        result.put("exams", profileRepository.findExamsWithMandatoryFlag(id));

        return result;
    }

    // Уникальные формы сдачи из базы — для селекта в админке
    @GetMapping("/exams/formy-sdachi")
    public List<String> getFormySdachi() {
        return trebExamRepository.findAll().stream()
                .map(TrebExam::getFormaSdachi)
                .filter(f -> f != null && !f.isBlank())
                .distinct()
                .sorted()
                .toList();
    }

    @GetMapping("/napravleniya/{id}")
    public ResponseEntity<?> getOneForAdmin(@PathVariable Integer id) {
        return napravlenieRepository.findById(id)
                .<ResponseEntity<?>>map(n -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", n.getId());
                    m.put("kod", n.getKod());
                    m.put("name", n.getName());
                    m.put("opisanie", n.getOpisanie());
                    m.put("fakultetId", n.getFakultet() != null ? n.getFakultet().getId() : null);
                    m.put("sphereIds", n.getSpheres() != null
                            ? n.getSpheres().stream().map(Sphere::getId).toList()
                            : List.of());
                    m.put("professionIds", n.getProfessions() != null
                            ? n.getProfessions().stream().map(Profession::getId).toList()
                            : List.of());

                    return ResponseEntity.ok(m);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/fakultet/{fakultetId}/napravleniya")
    public ResponseEntity<?> create(@PathVariable Integer fakultetId, @RequestBody Map<String, Object> body) {
        Fakultet fakultet = fakultetRepository.findById(fakultetId).orElse(null);
        if (fakultet == null) return ResponseEntity.notFound().build();

        Napravlenie n = new Napravlenie();
        n.setId(null);
        n.setKod((String) body.get("kod"));
        n.setName((String) body.get("name"));
        n.setOpisanie((String) body.get("opisanie"));
        n.setFakultet(fakultet);
        applySpheres(n, body.get("sphereIds"));
        applyProfessions(n, body.get("professionIds"));

        return ResponseEntity.ok(napravlenieRepository.save(n));
    }

    @PutMapping("/napravleniya/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        Napravlenie n = napravlenieRepository.findById(id).orElse(null);
        if (n == null) return ResponseEntity.notFound().build();

        if (body.containsKey("kod")) n.setKod((String) body.get("kod"));
        if (body.containsKey("name")) n.setName((String) body.get("name"));
        if (body.containsKey("opisanie")) n.setOpisanie((String) body.get("opisanie"));
        applySpheres(n, body.get("sphereIds"));
        applyProfessions(n, body.get("professionIds"));
        return ResponseEntity.ok(napravlenieRepository.save(n));
    }

    private void applySpheres(Napravlenie n, Object sphereIdsObj) {
        if (sphereIdsObj == null) return;
        List<Integer> ids = ((List<?>) sphereIdsObj).stream()
                .map(v -> Integer.valueOf(String.valueOf(v)))
                .toList();
        n.setSpheres(new HashSet<>(sphereRepository.findAllById(ids)));
    }

    @DeleteMapping("/napravleniya/{id}")
    @Transactional
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        Napravlenie n = napravlenieRepository.findById(id).orElse(null);
        if (n == null) return ResponseEntity.notFound().build();

        // Профили — прямые дети направления: пока они есть, не удаляем
        if (n.getProfiles() != null && !n.getProfiles().isEmpty()) {
            return ResponseEntity.status(409).body(Map.of(
                    "message", "Нельзя удалить направление: сначала удалите его профили"));
        }

        // Чистим связи многие-ко-многим, чтобы не остались строки-сироты
        n.getSpheres().clear();
        n.getProfessions().clear();
        napravlenieRepository.saveAndFlush(n);
        napravlenieRepository.delete(n);

        return ResponseEntity.ok(Map.of("message", "Удалено"));
    }

    // Админский список профилей направления — построчно, по одной строке на профиль
    @GetMapping("/napravlenie/{id}/profili-admin")
    public List<Map<String, Object>> getProfiliForAdmin(@PathVariable Integer id) {
        return profileRepository.findProfilesStatsByNapravlenieId(id).stream()
                .map(s -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("profileId", s.getProfileId());
                    m.put("name", s.getName());
                    m.put("forma", s.getForma());
                    m.put("uroven", s.getUroven());
                    m.put("srokObuchMes", s.getSrokObuchMes() != null ? s.getSrokObuchMes() : 0);
                    m.put("budgetPlaces", s.getBudgetPlaces() != null ? s.getBudgetPlaces().intValue() : 0);
                    m.put("budgetMinScore", s.getBudgetMinScore() != null ? s.getBudgetMinScore() : 0);
                    m.put("paidPlaces", s.getPaidPlaces() != null ? s.getPaidPlaces().intValue() : 0);
                    m.put("paidMinScore", s.getPaidMinScore() != null ? s.getPaidMinScore() : 0);
                    m.put("paidMinPrice", s.getPaidMinPrice() != null ? s.getPaidMinPrice() : 0);
                    return m;
                })
                .toList();
    }

    @GetMapping("/napravleniya/all")
    public List<Map<String, Object>> getAllForAdmin() {
        return napravlenieRepository.findAll().stream().map(n -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", n.getId());
            m.put("kod", n.getKod());
            m.put("name", n.getName());
            return m;
        }).toList();
    }

    private Integer toInt(Object o) {
        if (o == null) return 0;
        return Integer.valueOf(String.valueOf(o));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> subMap(Map<String, Object> parent, String key) {
        Object o = parent.get(key);
        return o instanceof Map ? (Map<String, Object>) o : Map.of();
    }

    // Справочники для селектов формы и уровня
    @GetMapping("/form-obuch")
    public List<FormObuch> getFormObuch() { return formObuchRepository.findAll(); }

    @GetMapping("/ur-obraz")
    public List<UrObraz> getUrObraz() { return urObrazRepository.findAll(); }

    // Создание профиля: одна строка Profile + два PostInfo (бюджет/платно) + экзамены + файлы
    @PostMapping("/napravlenie/{id}/profili")
    @Transactional
    public ResponseEntity<?> createProfile(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        Napravlenie n = napravlenieRepository.findById(id).orElse(null);
        if (n == null) return ResponseEntity.notFound().build();

        Profile p = new Profile();
        p.setName((String) body.get("name"));
        p.setSrokObuchMes(toInt(body.get("srokObuchMes")));
        p.setNapravlenie(n);
        p.setFormObuch(formObuchRepository.findById(toInt(body.get("formId"))).orElse(null));
        p.setUrObraz(urObrazRepository.findById(toInt(body.get("urId"))).orElse(null));
        p = profileRepository.save(p);

        Integer god = java.time.Year.now().getValue();
        savePostInfo(p, OSNOV_BUDGET, subMap(body, "budget"), god);
        savePostInfo(p, OSNOV_PAID, subMap(body, "paid"), god);
        saveExams(p, body.get("exams"));
        saveFiles(p, body.get("files"));

        return ResponseEntity.ok(Map.of("id", p.getId()));
    }

    private void savePostInfo(Profile p, String osnovName, Map<String, Object> data, Integer god) {
        PostInfo pi = new PostInfo();
        pi.setProfile(p);
        pi.setKolMest(toInt(data.get("places")));
        pi.setProhodnoi(toInt(data.get("score")));
        pi.setStoimost(toInt(data.get("price"))); // у бюджета будет 0 — поля nullable=false
        pi.setGod(god);
        osnovPriemaRepository.findByName(osnovName).ifPresent(pi::setOsnovPriema);
        postInfoRepository.save(pi);
    }

    @SuppressWarnings("unchecked")
    private void saveExams(Profile p, Object examsObj) {
        if (!(examsObj instanceof List<?> list) || list.isEmpty()) return;

        // Экзамены привязываем к постинфо бюджета
        PostInfo budget = postInfoRepository.findByProfileId(p.getId()).stream()
                .filter(pi -> pi.getOsnovPriema() != null && OSNOV_BUDGET.equals(pi.getOsnovPriema().getName()))
                .findFirst().orElse(null);
        if (budget == null) return;

        Ispitania isp = new Ispitania();
        isp.setPostInfo(budget);
        isp = ispitaniaRepository.save(isp);

        int autoPriority = 1;
        for (Object o : list) {
            if (!(o instanceof Map<?, ?> row)) continue;
            String name = String.valueOf(row.get("name"));
            if (name == null || name.isBlank()) continue;

            Exam exam = examRepository.findByName(name).orElseGet(() -> {
                Exam e = new Exam();
                e.setName(name);
                return examRepository.save(e);
            });

            TrebExam te = new TrebExam();
            te.setIspitania(isp);
            te.setExam(exam);
            te.setPriority(row.get("priority") != null ? toInt(row.get("priority")) : autoPriority);
            if (row.get("minBall") != null) te.setMinBall(toInt(row.get("minBall")));
            te.setFormaSdachi(row.get("formaSdachi") != null && !String.valueOf(row.get("formaSdachi")).isBlank()
                    ? String.valueOf(row.get("formaSdachi")) : "ЕГЭ");
            trebExamRepository.save(te);
            autoPriority++;
        }
    }

    private void saveFiles(Profile p, Object filesObj) {
        if (!(filesObj instanceof List<?> files)) return;
        for (Object o : files) {
            if (!(o instanceof Map<?, ?> f)) continue;
            ProfileFile pf = new ProfileFile();
            pf.setProfileId(p.getId());
            pf.setName(String.valueOf(f.get("name")));
            pf.setFileUrl(String.valueOf(f.get("url")));
            profileFileRepository.save(pf);
        }
    }

    // Чтение одного профиля для админки (отдельный путь — /profil/{id} уже занят публичной страницей)
    @GetMapping("/profil/{id}/admin-edit")
    @Transactional
    public ResponseEntity<?> getProfileForAdmin(@PathVariable Integer id) {
        Profile p = profileRepository.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();

        Map<String, Object> m = new HashMap<>();
        m.put("id", p.getId());
        m.put("name", p.getName());
        m.put("srokObuchMes", p.getSrokObuchMes());
        m.put("formId", p.getFormObuch() != null ? p.getFormObuch().getId() : null);
        m.put("urId", p.getUrObraz() != null ? p.getUrObraz().getId() : null);

        List<PostInfo> infos = postInfoRepository.findByProfileId(id);
        for (PostInfo pi : infos) {
            boolean isPaid = pi.getOsnovPriema() != null && OSNOV_PAID.equals(pi.getOsnovPriema().getName());
            Map<String, Object> d = new HashMap<>();
            d.put("places", pi.getKolMest());
            d.put("score", pi.getProhodnoi());
            d.put("price", pi.getStoimost());
            m.put(isPaid ? "paid" : "budget", d);
        }

       // Собираем экзамены со всех постинфо, убирая повторы по имени предмета
        Map<String, Map<String, Object>> uniqueExamsMap = new LinkedHashMap<>();
        for (PostInfo pi : infos) {
            for (Ispitania isp : ispitaniaRepository.findByPostInfoId(pi.getId())) {
                for (TrebExam te : trebExamRepository.findByIspitaniaId(isp.getId())) {
                    if (te.getExam() == null) continue;

                    String examName = te.getExam().getName();
                    uniqueExamsMap.putIfAbsent(examName, Map.of(
                            "name", examName,
                            "priority", te.getPriority() != null ? te.getPriority() : 0,
                            "minBall", te.getMinBall() != null ? te.getMinBall() : 0,
                            "formaSdachi", te.getFormaSdachi() != null ? te.getFormaSdachi() : ""
                    ));
                }
            }
        }
        List<Map<String, Object>> exams = new ArrayList<>(uniqueExamsMap.values());
        exams.sort(Comparator.comparingInt(ex -> (Integer) ex.getOrDefault("priority", 0)));
        m.put("exams", exams);


        m.put("files", profileFileRepository.findByProfileId(id).stream()
                .map(f -> Map.of("name", f.getName() != null ? f.getName() : "",
                        "url", f.getFileUrl() != null ? f.getFileUrl() : ""))
                .toList());

        return ResponseEntity.ok(m);
    }

    @PutMapping("/profil/{id}")
    @Transactional
    public ResponseEntity<?> updateProfile(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        Profile p = profileRepository.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();

        p.setName((String) body.get("name"));
        p.setSrokObuchMes(toInt(body.get("srokObuchMes")));
        if (body.get("formId") != null) {
            p.setFormObuch(formObuchRepository.findById(toInt(body.get("formId"))).orElse(p.getFormObuch()));
        }
        if (body.get("urId") != null) {
            p.setUrObraz(urObrazRepository.findById(toInt(body.get("urId"))).orElse(p.getUrObraz()));
        }
        profileRepository.save(p);

        Integer god = java.time.Year.now().getValue();
        Map<String, Object> budget = subMap(body, "budget");
        Map<String, Object> paid = subMap(body, "paid");

        List<PostInfo> infos = postInfoRepository.findByProfileId(id);
        for (PostInfo pi : infos) {
            boolean isPaid = pi.getOsnovPriema() != null && OSNOV_PAID.equals(pi.getOsnovPriema().getName());
            Map<String, Object> src = isPaid ? paid : budget;
            pi.setKolMest(toInt(src.get("places")));
            pi.setProhodnoi(toInt(src.get("score")));
            if (isPaid) pi.setStoimost(toInt(src.get("price")));
            pi.setGod(god);
            postInfoRepository.save(pi);
        }

        // Экзамены и файлы пересоздаём: сначала TrebExam (на него ссылается FK), потом Ispitania
        for (PostInfo pi : infos) {
            for (Ispitania isp : ispitaniaRepository.findByPostInfoId(pi.getId())) {
                trebExamRepository.deleteAll(trebExamRepository.findByIspitaniaId(isp.getId()));
            }
            ispitaniaRepository.deleteAll(ispitaniaRepository.findByPostInfoId(pi.getId()));
        }
        saveExams(p, body.get("exams"));

        profileFileRepository.deleteAll(profileFileRepository.findByProfileId(id));
        saveFiles(p, body.get("files"));

        return ResponseEntity.ok(Map.of("message", "Обновлено"));
    }

    @DeleteMapping("/profil/{id}")
    @Transactional
    public ResponseEntity<?> deleteProfile(@PathVariable Integer id) {
        Profile p = profileRepository.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();

        try {
            profileFileRepository.deleteAll(profileFileRepository.findByProfileId(id));
            for (PostInfo pi : postInfoRepository.findByProfileId(id)) {
                for (Ispitania isp : ispitaniaRepository.findByPostInfoId(pi.getId())) {
                    trebExamRepository.deleteAll(trebExamRepository.findByIspitaniaId(isp.getId()));
                }
                ispitaniaRepository.deleteAll(ispitaniaRepository.findByPostInfoId(pi.getId()));
            }
            postInfoRepository.deleteAll(postInfoRepository.findByProfileId(id));
            profileRepository.delete(p);
            return ResponseEntity.ok(Map.of("message", "Удалено"));
        } catch (Exception e) {
            return ResponseEntity.status(409).body(Map.of("message", "Не удалось удалить профиль"));
        }
    }

    private void applyProfessions(Napravlenie n, Object profIdsObj) {
        if (profIdsObj == null) return;
        List<Integer> ids = ((List<?>) profIdsObj).stream()
                .map(v -> Integer.valueOf(String.valueOf(v)))
                .toList();
        n.setProfessions(new HashSet<>(professionRepository.findAllById(ids)));
    }

}
