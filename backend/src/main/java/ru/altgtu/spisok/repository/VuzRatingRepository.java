package ru.altgtu.spisok.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.altgtu.spisok.entity.VuzRating;

import java.util.List;
import java.util.Optional;

public interface VuzRatingRepository extends JpaRepository<VuzRating, Integer> {

    Optional<VuzRating> findBySourceAndYearAndVuzName(String source, Integer year, String vuzName);

    List<VuzRating> findBySourceAndYearOrderByRankAsc(String source, Integer year);

    // Поиск рейтинга для конкретного вуза по части названия
    List<VuzRating> findByVuzNameContainingIgnoreCaseAndSource(String vuzName, String source);

    Optional<VuzRating> findBySourceAndYearAndCategoryAndVuzName(
            String source, Integer year, String category, String vuzName);

    List<VuzRating> findBySourceAndYearAndCategoryOrderByRankAsc(
            String source, Integer year, String category);

    List<VuzRating> findByVuzIdIn(List<Integer> ids);

    List<VuzRating> findByVuzIsNull();

}