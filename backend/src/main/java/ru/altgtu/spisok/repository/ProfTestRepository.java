package ru.altgtu.spisok.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.altgtu.spisok.entity.ProfTest;

public interface ProfTestRepository extends JpaRepository<ProfTest, Integer> {
}