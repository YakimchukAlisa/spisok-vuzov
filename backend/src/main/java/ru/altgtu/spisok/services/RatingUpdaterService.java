package ru.altgtu.spisok.services;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.altgtu.spisok.entity.VuzRating;
import ru.altgtu.spisok.repository.VuzRatingRepository;
import ru.altgtu.spisok.services.MRateParserService;
import ru.altgtu.spisok.services.RaexParserService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static tools.jackson.core.internal.shaded.fdp.JavaBigDecimalParser.parseBigDecimal;

@Service
@RequiredArgsConstructor
public class RatingUpdaterService {

    private static final String SOURCE = "RAEX";
    private static final int YEAR = 2026;

    private final ru.altgtu.spisok.services.VuzMatcherService matcher;
    private final RaexParserService parser;
    private final VuzRatingRepository repository;
    private final MRateParserService mRateParser;

    // Раз в месяц, 1-го числа в 03:00
    @Scheduled(cron = "0 0 3 1 * *")
    public void updateRaex() {
        try {
            List<RaexParserService.RaexRow> rows = parser.parse(YEAR);

            for (RaexParserService.RaexRow r : rows) {
                VuzRating rating = repository
                        .findBySourceAndYearAndVuzName(SOURCE, YEAR, r.vuzName())
                        .orElseGet(VuzRating::new);

                rating.setSource(SOURCE);
                rating.setYear(YEAR);
                rating.setVuzName(r.vuzName());
                rating.setRank(r.rank());
                rating.setScore(parseBigDecimal(r.score()));
                rating.setLastYearRank(r.lastYearRank());
                rating.setEducationRank(parseInt(r.educationRank()));
                rating.setDemandRank(parseInt(r.demandRank()));
                rating.setScienceRank(parseInt(r.scienceRank()));
                rating.setUpdatedAt(LocalDateTime.now());
                if (rating.getVuz() == null) {
                    matcher.match(r.vuzName()).ifPresent(rating::setVuz);
                }

                repository.save(rating);
            }

            System.out.println("RAEX обновлён: " + rows.size() + " строк");
        } catch (Exception e) {
            System.err.println("Ошибка обновления RAEX: " + e.getMessage());
        }
    }

    // Ручной запуск (например, через админку или curl)
    public int updateRaexNow() {
        try {
            List<RaexParserService.RaexRow> rows = parser.parse(YEAR);
            for (RaexParserService.RaexRow r : rows) {
                VuzRating rating = repository
                        .findBySourceAndYearAndVuzName(SOURCE, YEAR, r.vuzName())
                        .orElseGet(VuzRating::new);

                rating.setSource(SOURCE);
                rating.setYear(YEAR);
                rating.setVuzName(r.vuzName());
                rating.setRank(r.rank());
                rating.setScore(parseBigDecimal(r.score()));
                rating.setLastYearRank(r.lastYearRank());
                rating.setEducationRank(parseInt(r.educationRank()));
                rating.setDemandRank(parseInt(r.demandRank()));
                rating.setScienceRank(parseInt(r.scienceRank()));
                rating.setUpdatedAt(LocalDateTime.now());

                repository.save(rating);
            }
            return rows.size();
        } catch (Exception e) {
            throw new RuntimeException("Не удалось обновить RAEX", e);
        }
    }

    @Scheduled(cron = "0 30 3 1 * *") // 1-го числа в 3:30
    public void updateMRate() {
        try {
            List<MRateParserService.MRateRow> rows = mRateParser.parse();

            for (MRateParserService.MRateRow r : rows) {
                VuzRating rating = repository
                        .findBySourceAndYearAndCategoryAndVuzName(
                                "M-RATE", 2026, r.category(), r.vuzName())
                        .orElseGet(VuzRating::new);

                rating.setSource("M-RATE");
                rating.setCategory(r.category());
                rating.setYear(2026);
                rating.setMonth(r.monthNumber());
                rating.setVuzName(r.vuzName());
                rating.setRank(r.rank());
                rating.setScore(r.score() != null
                        ? BigDecimal.valueOf(r.score()) : null);
                rating.setUpdatedAt(LocalDateTime.now());
                repository.save(rating);
            }

            System.out.println("M-RATE обновлён: " + rows.size() + " строк");
        } catch (Exception e) {
            System.err.println("Ошибка обновления M-RATE: " + e.getMessage());
        }
    }

    public int updateMRateNow() {
        try {
            List<MRateParserService.MRateRow> rows = mRateParser.parse();
            for (MRateParserService.MRateRow r : rows) {
                VuzRating rating = repository
                        .findBySourceAndYearAndCategoryAndVuzName(
                                "M-RATE", 2026, r.category(), r.vuzName())
                        .orElseGet(VuzRating::new);

                rating.setSource("M-RATE");
                rating.setCategory(r.category());
                rating.setYear(2026);
                rating.setMonth(r.monthNumber());
                rating.setVuzName(r.vuzName());
                rating.setRank(r.rank());
                rating.setScore(r.score() != null
                        ? BigDecimal.valueOf(r.score()) : null);
                rating.setUpdatedAt(LocalDateTime.now());
                repository.save(rating);
            }
            return rows.size();
        } catch (Exception e) {
            throw new RuntimeException("Не удалось обновить M-RATE", e);
        }
    }

    private BigDecimal parseBigDecimal(String s) {
        try { return new BigDecimal(s); } catch (Exception e) { return null; }
    }

    private Integer parseInt(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return null; }
    }

    public int linkAll() {
        List<VuzRating> unrated = repository.findByVuzIsNull();
        int linked = 0;
        for (VuzRating r : unrated) {
            matcher.match(r.getVuzName()).ifPresent(vuz -> {
                r.setVuz(vuz);
                repository.save(r);
            });
            linked++;
        }
        return linked;
    }
}
