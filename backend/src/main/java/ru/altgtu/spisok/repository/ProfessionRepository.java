package ru.altgtu.spisok.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.altgtu.spisok.entity.Profession;

import java.util.List;

public interface ProfessionRepository extends JpaRepository<Profession, Integer> {

    // Профессии сферы — функция СУБД
    @Query(value = "SELECT * FROM find_professions_by_sphere(:sphereId)", nativeQuery = true)
    List<ProfessionDtoProjection> findProfessionsBySphereId(@Param("sphereId") Integer sphereId);

    interface ProfessionDtoProjection {
        Integer getId();
        String getName();
        String getDescription();
    }

    // Количество профессий по коду направления — функция СУБД
    @Query(value = "SELECT count_professions_by_kod(:kod)", nativeQuery = true)
    Long countProfessionsBySphereAndKod(@Param("kod") String kod);

    @Query(value = """
        SELECT s."Name"
        FROM "Skills" s
        JOIN "Skills_Profession" sp ON sp."ID_Skills" = s."ID_Skills"
        WHERE sp."ID_Profession" = :profId
        """, nativeQuery = true)
    List<String> findSkillsByProfessionId(@Param("profId") Integer profId);

    @Query(value = """
        SELECT sf."Name"
        FROM "Suitable_for" sf
        JOIN "Suitable_for_Profession" sfp ON sfp."ID_Suitable_for" = sf."ID_Suitable_for"
        WHERE sfp."ID_Profession" = :profId
        """, nativeQuery = true)
    List<String> findSuitableForByProfessionId(@Param("profId") Integer profId);

    // Направления профессии со счётчиками — функция СУБД
    @Query(value = "SELECT * FROM find_napravleniya_by_profession(:profId)", nativeQuery = true)
    List<NapravlenieShortProjection> findNapravleniyaByProfessionId(@Param("profId") Integer profId);

    @Query(value = "SELECT * FROM find_professions_by_napravlenie(:kod)", nativeQuery = true)
    List<ProfessionDtoProjection> findProfessionsByNapravlenie(@Param("kod") String kod);

    interface NapravlenieShortProjection {
        Integer getId();

        String getKod();

        String getName();

        String getOpisanie();

        Long getVuzCount();

        Long getProfessionCount();

        String getUroven();
    }

    @Query(value = "SELECT * FROM get_professions_admin()", nativeQuery = true)
    List<ProfessionAdminRow> findProfessionsAdmin();

    interface ProfessionAdminRow {
        Integer getId();
        String getName();
        String getDescription();
        Long getSpecCount();
    }

    @Query(value = "SELECT * FROM get_profession_details(:id)", nativeQuery = true)
    ProfessionDetailsRow findProfessionDetails(@Param("id") Integer id);

    interface ProfessionDetailsRow {
        Integer getId();
        String getName();
        String getDescription();
        String getSuitableForText();
        Long getSpecCount();
        String getSkills();
        String getSuitableFor();
        String getSalaryLevels();
    }

    public interface SphereProfessionProjection {
        Integer getId();
        String getName();
        String getDescription();
        Long getSpecCount();
    }

    @Query(value = "SELECT * FROM get_professions_by_sphere(:sphereId)", nativeQuery = true)
    List<SphereProfessionProjection> findProfessionsBySphereIdWithCounts(@Param("sphereId") Integer sphereId);

    @Query(value = """
    SELECT 
        l."Name" AS level,
        sl."Start" AS start,
        sl."End" AS end
    FROM "Salary_levels" sl
    JOIN "Level" l ON l."ID_Level" = sl."ID_Level"
    WHERE sl."ID_Profession" = :profId
    ORDER BY sl."ID_Level"
    """, nativeQuery = true)
    List<SalaryLevelProjection> findSalaryLevelsByProfessionId(@Param("profId") Integer profId);

    interface SalaryLevelProjection {
        String getLevel();

        Integer getStart();

        Integer getEnd();
    }
}
