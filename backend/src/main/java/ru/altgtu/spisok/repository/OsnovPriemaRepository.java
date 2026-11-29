package ru.altgtu.spisok.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.altgtu.spisok.entity.OsnovPriema;

import java.util.Optional;

@Repository
public interface OsnovPriemaRepository extends JpaRepository<OsnovPriema, Integer> {
    Optional<OsnovPriema> findByName(String name);
}