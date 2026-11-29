package ru.altgtu.spisok.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.altgtu.spisok.entity.Vopros;

import java.util.List;

public interface VoprosRepository extends JpaRepository<Vopros, Integer> {
    List<Vopros> findByTestIdOrderByIdAsc(Integer testId);

    @Query("select coalesce(max(v.id), 0) + 1 from Vopros v")
    Integer findNextId();

}
