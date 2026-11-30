package ru.altgtu.spisok.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.altgtu.spisok.dto.AdmissionResultRow;
import ru.altgtu.spisok.entity.Napravlenie;
import java.util.List;
import java.util.Map;

public interface NapravlenieRepository extends JpaRepository<Napravlenie, Integer> {

    // Возвращает направления конкретного вуза
    @Query("SELECT n FROM Napravlenie n WHERE n.fakultet.vuz.id = :vuzId")
    List<Napravlenie> findByVuzId(@Param("vuzId") Integer vuzId);


    // НОВЫЙ запрос 1: все экзамены (ЕГЭ) для всех направлений вуза — ОДИН запрос
    @Query(value = "SELECT * FROM find_exams_by_kod(:kod)", nativeQuery = true)
    List<String> findExamsByKod(@Param("kod") String kod);


    // Интерфейс-проекция для findNapravleniyaWithStatsByVuzId
    interface NapravlenieStatsProjection {
        Integer getId();

        String getKod();

        String getName();

        String getOpisanie();

        Integer getFakultetId();

        String getFakultet();

        Integer getBudgetPlaces();

        Integer getBudgetMinScore();

        Integer getPaidPlaces();

        Integer getPaidMinScore();

        Integer getPaidMinPrice();

        String getUroven();
    }

    // Интерфейс-проекция для findExamsByVuzId
    interface NapravlenieExamProjection {
        Integer getNapravlenieId();

        String getExamName();
    }

    @Query(value = "SELECT * FROM find_profile_stats_by_vuz(:vuzId)", nativeQuery = true)
    List<ProfileStatsForVuzProjection> findProfileStatsByVuzId(@Param("vuzId") Integer vuzId);


    // Интерфейс-проекция для findProfileStatsByVuzId
    interface ProfileStatsForVuzProjection {
        Integer getNapravlenieId();

        Integer getProfileId();

        String getProfileName();

        String getForma();

        Integer getSrokObuchMes();

        Integer getBudgetPlaces();

        Integer getBudgetMinScore();

        Integer getPaidPlaces();

        Integer getPaidMinScore();

        Integer getPaidMinPrice();

        String getUroven();
    }

    List<Napravlenie> findByFakultetId(Integer fakultetId);

    @Query(value = "SELECT * FROM find_spheres_by_vuz(:vuzId)", nativeQuery = true)
    List<NapravlenieSphereProjection> findSpheresByVuzId(@Param("vuzId") Integer vuzId);

    // 1. Найти все направления по коду (например, "09.03.01")
    List<Napravlenie> findByKod(String kod);

    // 2. Найти направления, связанные с профессиями из списка
    @Query("SELECT DISTINCT n FROM Napravlenie n JOIN n.professions p WHERE p.id IN :profIds")
    List<Napravlenie> findByProfessionIds(@Param("profIds") List<Integer> profIds);

    // 3. Найти направления по ID сферы
    @Query("SELECT n FROM Napravlenie n JOIN n.spheres s WHERE s.id = :sphereId")
    List<Napravlenie> findBySphereId(@Param("sphereId") Integer sphereId); // Замените старый нативный метод на этот

    @Query(value = "SELECT * FROM find_abstract_by_sphere(:sphereId)", nativeQuery = true)
    List<AbstractNapravlenieProjection> findAbstractBySphereId(@Param("sphereId") Integer sphereId);

    @Query(value = "SELECT count_vuzes_by_kod(:kod)", nativeQuery = true)
    Long countVuzesByKod(@Param("kod") String kod);

    @Query(value = "SELECT * FROM find_levels_by_kod(:kod)", nativeQuery = true)
    List<String> findLevelsByKod(@Param("kod") String kod);

    interface NapravlenieSphereProjection {
        Integer getNapravlenieId();

        Integer getSphereId();
    }

    public interface AbstractNapravlenieProjection {
        Integer getId();

        String getKod();

        String getName();

        String getOpisanie();

        Long getVuzCount();

        String getUroven();

        String getLogoUrl();
    }

    @Query(value = "SELECT count_specialties_by_profession(:professionId)", nativeQuery = true)
    Long countSpecialtiesByProfessionId(@Param("professionId") Integer professionId);

    @Query(value = "SELECT * FROM find_exams_by_vuz(:vuzId)", nativeQuery = true)
    List<NapravlenieExamProjection> findExamsByVuzId(@Param("vuzId") Integer vuzId);

    @Query(value = "SELECT * FROM find_napravleniya_with_stats(:vuzId)", nativeQuery = true)
    List<NapravlenieStatsProjection> findNapravleniyaWithStatsByVuzId(@Param("vuzId") Integer vuzId);

    public interface ExamsMandatoryProjection {
        String getName();
        Boolean getMandatory();
        Boolean getIsege();
        Integer getMinball();
        Integer getPriority();
    }

    @Query(value = "SELECT * FROM check_admission_everywhere(:kod, CAST(:scores AS jsonb))",
            nativeQuery = true)
    List<AdmissionResultRow> checkAdmission(@Param("kod") String kod, @Param("scores") String scoresJson);

    @Query(value = """
    SELECT * FROM v_similar WHERE src_id = :id ORDER BY kod
    """, nativeQuery = true)
    List<SimilarNapravlenieProjection> findSimilar(@Param("id") Integer id);

    public interface SimilarNapravlenieProjection {
        Integer getId();
        String getKod();
        String getName();
        String getOpisanie();
        Long getVuzCount();
        String getLevels();
        Long getProfessionCount();
    }

    @Query(value = "SELECT * FROM v_popular", nativeQuery = true)
    List<PopularNapravlenieProjection> findPopular();
    public interface PopularNapravlenieProjection {
        Integer getId();
        String getKod();
        String getName();
        String getOpisanie();
        Long getFavCount();
        Long getVuzCount();
        Long getProfessionCount();
        String getLevels();
    }

}
