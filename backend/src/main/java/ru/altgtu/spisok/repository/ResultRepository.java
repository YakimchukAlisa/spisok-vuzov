package ru.altgtu.spisok.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.altgtu.spisok.entity.Result;

import java.util.List;

@Repository
public interface ResultRepository extends JpaRepository<Result, Integer> {

    // Результаты пользователя — от последних к первым
    List<Result> findByUserIdOrderByDataProhozhdeniaDesc(Integer userId);

}
