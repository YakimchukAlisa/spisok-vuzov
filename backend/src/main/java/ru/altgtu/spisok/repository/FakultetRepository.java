package ru.altgtu.spisok.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.altgtu.spisok.entity.Fakultet;
import java.util.List;

public interface FakultetRepository extends JpaRepository<Fakultet, Integer> {

    // 1. Возвращает просто список факультетов для вуза
    List<Fakultet> findByVuzId(Integer vuzId);

    // 2. Сложный запрос для карточек с полной статистикой
    @Query(value = "SELECT * FROM find_fakultet_stats_by_vuz(:vuzId)", nativeQuery = true)
    List<FakultetStatsProjection> findFakultetStatsByVuzId(@Param("vuzId") Integer vuzId);

    @Query(value = "SELECT * FROM get_favorites_fak_stats(CAST(:ids AS integer[]))", nativeQuery = true)
    List<FakultetStatsProjection> findFavoritesFakStats(@Param("ids") List<Integer> ids);

    // Интерфейс-проекция для маппинга результата запроса
    interface FakultetStatsProjection {
        Integer getId();
        String getDescription();
        String getFullName();
        String getShortName();
        String getImageUrl();

        Integer getBachelorDirections();
        Integer getBachelorBudgetPlaces();
        Integer getBachelorPaidPlaces();
        Integer getBachelorMinPrice();

        Integer getMasterDirections();
        Integer getMasterBudgetPlaces();
        Integer getMasterPaidPlaces();
        Integer getMasterMinPrice();
    }
}