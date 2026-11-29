package ru.altgtu.spisok.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.altgtu.spisok.dto.VuzCardDto;
import ru.altgtu.spisok.entity.Vuz;

import java.util.List;

@Repository
public interface VuzRepository extends JpaRepository<Vuz, Integer> {

    // Карточки всех вузов со статистикой — функция СУБД
    @Query(value = "SELECT * FROM v_vuz_cards ORDER BY id", nativeQuery = true)
    List<VuzCardDto> findAllVuzCards();

    // Средний проходной по вузу: бюджет и платное; считает функция get_avg_passing_scores в БД
    @Query(value = "SELECT * FROM get_avg_passing_scores(string_to_array(:ids, ',')::int[])", nativeQuery = true)
    List<VuzPassingScoreProjection> findAvgPassingScores(@Param("ids") String ids);

    // Количество направлений по вузам; считает функция get_directions_count в БД
    @Query(value = "SELECT * FROM get_directions_count(string_to_array(:ids, ',')::int[])", nativeQuery = true)
    List<VuzDirectionsCountProjection> findDirectionsCounts(@Param("ids") String ids);

    interface VuzPassingScoreProjection {
        Integer getVuzId();
        Double getAvgBudget();
        Double getAvgPaid();
    }

    interface VuzDirectionsCountProjection {
        Integer getVuzId();
        Long getDirectionsCount();
    }

    // Детальная карточка вуза — функция СУБД
    @Query(value = "SELECT * FROM get_vuz_details(:id)", nativeQuery = true)
    VuzDtoProjection findVuzDetailsById(@Param("id") Integer id);

    interface VuzDtoProjection {
        Integer getId();

        String getName();

        String getAbbreviatura();

        String getOpisanie();

        String getAdress();

        String getSite();

        String getEmail();

        String getPhone();

        String getImageUrl();

        String getLogoUrl();

        String getVkUrl();

        String getTelegramUrl();

        String getMaxUrl();

        Integer getBudgetPlaces();

        Integer getBudgetMinScore();

        Integer getPaidPlaces();

        Integer getPaidMinScore();

        Integer getPaidMinPrice();

        Integer getTotalPrograms();
    }
}
