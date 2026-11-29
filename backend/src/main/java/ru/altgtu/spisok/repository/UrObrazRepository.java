package ru.altgtu.spisok.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.altgtu.spisok.entity.UrObraz;

@Repository
public interface UrObrazRepository extends JpaRepository<UrObraz, Integer> {}
