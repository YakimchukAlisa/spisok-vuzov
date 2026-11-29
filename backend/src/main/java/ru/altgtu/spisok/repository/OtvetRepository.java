package ru.altgtu.spisok.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.altgtu.spisok.entity.Otvet;
import java.util.List;

public interface OtvetRepository extends JpaRepository<Otvet, Integer> {
    List<Otvet> findByVoprosId(Integer voprosId);
    void deleteByVoprosId(Integer voprosId);

    @Query("select coalesce(max(o.id), 0) + 1 from Otvet o")
    Integer findNextId();
}
