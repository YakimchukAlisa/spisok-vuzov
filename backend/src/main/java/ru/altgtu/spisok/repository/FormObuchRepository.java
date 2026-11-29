package ru.altgtu.spisok.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.altgtu.spisok.entity.FormObuch;

@Repository
public interface FormObuchRepository extends JpaRepository<FormObuch, Integer> {}