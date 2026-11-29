package ru.altgtu.spisok.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.altgtu.spisok.entity.Vuz;
import ru.altgtu.spisok.repository.VuzRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VuzMatcherService {

    private final VuzRepository vuzRepository;

    private List<Vuz> allVuzes;

    /** Ручной маппинг: нормализованное название из рейтинга → аббревиатура вуза в БД. */
    private static final Map<String, String> ALIASES = Map.of(
            "алтайский государственный университет", "АлтГУ",
            "алтайский государственный технический университет", "АлтГТУ",
            "алтайский государственный технический университет имени и ии ползунова", "АлтГТУ",
            "новосибирский национальный исследовательский государственный университет", "НГУ"
    );

    public Optional<Vuz> match(String sourceName) {
        if (sourceName == null || sourceName.isBlank()) return Optional.empty();

        List<Vuz> vuzes = getCached();
        String norm = normalize(sourceName);

        // 1. Точное совпадение нормализованного названия
        Optional<Vuz> exact = vuzes.stream()
                .filter(v -> normalize(v.getName()).equals(norm))
                .findFirst();
        if (exact.isPresent()) return exact;

        // 2. Аббревиатура («НГУ», «АлтГТУ»)
        String noSpaces = norm.replace(" ", "");
        Optional<Vuz> byAbbr = vuzes.stream()
                .filter(v -> v.getAbbreviatura() != null
                        && normalize(v.getAbbreviatura()).replace(" ", "").equals(noSpaces))
                .findFirst();
        if (byAbbr.isPresent()) return byAbbr;

        // 3. Ручной маппинг по нормализованному названию
        String abbr = ALIASES.get(norm);
        if (abbr != null) {
            return vuzes.stream()
                    .filter(v -> abbr.equals(v.getAbbreviatura()))
                    .findFirst();
        }

        return Optional.empty();
    }

    public void invalidateCache() {
        allVuzes = null;
    }

    private List<Vuz> getCached() {
        if (allVuzes == null) allVuzes = vuzRepository.findAll();
        return allVuzes;
    }

    private String normalize(String s) {
        return s == null ? "" : s.toLowerCase()
                .replace('ё', 'е')
                .replaceAll("[«»\"'(),]", " ")
                .replaceAll("\\.", " ")
                .replace(" им ", " имени ")
                .replaceAll("\\s+", " ")
                .trim();
    }
}
