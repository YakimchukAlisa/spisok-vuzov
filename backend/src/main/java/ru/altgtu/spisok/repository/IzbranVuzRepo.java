package ru.altgtu.spisok.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.altgtu.spisok.entity.IzbranVuz;

import java.util.List;
import java.util.Optional;

public interface IzbranVuzRepo extends JpaRepository<IzbranVuz, Integer> {
    List<IzbranVuz> findByUserId(Integer userId);
    Optional<IzbranVuz> findByUserIdAndVuzId(Integer userId, Integer vuzId);
    @Transactional
    void deleteByUserIdAndVuzId(Integer userId, Integer vuzId);
}
