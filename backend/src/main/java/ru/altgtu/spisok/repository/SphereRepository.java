package ru.altgtu.spisok.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.altgtu.spisok.entity.Sphere;

import java.util.List;

public interface SphereRepository extends JpaRepository<Sphere, Integer> {

    // Сферы со счётчиками направлений и профессий — функция СУБД
    @Query(value = "SELECT * FROM v_spheres_stats ORDER BY id", nativeQuery = true)
    List<SphereWithCountProjection> findAllWithCounts();

    interface SphereWithCountProjection {
        Integer getId();

        String getName();

        String getOpisanie();

        String getLogoUrl();

        Long getCnt();

        Long getProfCnt();
    }
}
