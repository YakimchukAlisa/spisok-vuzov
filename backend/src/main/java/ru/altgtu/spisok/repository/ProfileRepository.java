package ru.altgtu.spisok.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.altgtu.spisok.entity.Profile;

import java.util.List;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, Integer> {

    // Найти все профили по ID направления
    @Query("SELECT p FROM Profile p " +
            "JOIN FETCH p.formObuch " +
            "JOIN FETCH p.urObraz " +
            "WHERE p.napravlenie.id = :napravlenieId")
    List<Profile> findByNapravlenieId(@Param("napravlenieId") Integer napravlenieId);

    interface ProfileForSphereProjection {
        Integer getId();
        String getName();
        Integer getNapravlenieId();
        String getNapravlenieName();
        String getKod();
        String getUroven();
        String getForma();
    }

    @Query(value = "SELECT * FROM get_exams_with_mandatory_flag(:profileId)", nativeQuery = true)
    List<NapravlenieRepository.ExamsMandatoryProjection> findExamsWithMandatoryFlag(@Param("profileId") Integer profileId);

    // Базовая информация о профиле со статистикой — функция СУБД
    @Query(value = "SELECT * FROM v_profile_card WHERE profile_id = :id", nativeQuery = true)
    ProfileStatsProjection findProfileWithStatsById(@Param("profileId") Integer profileId);

    interface ProfileStatsProjection {
        Integer getId();
        String getName();
        String getNapravlenieName();
        String getKod();
        String getOpisanie();
        String getFakultetName();
        String getFakultetLogo();
        String getVuzName();
        String getForma();
        String getUroven();
        Integer getSrokObuchMes();
        Integer getVuzId();
        Integer getFacultyId();
        Long getBudgetPlaces();
        Integer getBudgetMinScore();
        Long getPaidPlaces();
        Integer getPaidMinScore();
        Integer getPaidMinPrice();
    }

    // Статистика всех профилей направления одним запросом — устраняет N+1
    @Query(value = "SELECT * FROM get_profiles_stats_by_napravlenie(:napravlenieId)", nativeQuery = true)
    List<ProfileFormsStatsProjection> findProfilesStatsByNapravlenieId(@Param("napravlenieId") Integer napravlenieId);

    interface ProfileFormsStatsProjection {
        Integer getProfileId();
        String getName();
        String getForma();
        String getUroven();
        Integer getSrokObuchMes();
        Long getBudgetPlaces();
        Integer getBudgetMinScore();
        Long getPaidPlaces();
        Integer getPaidMinScore();
        Integer getPaidMinPrice();
    }
}
