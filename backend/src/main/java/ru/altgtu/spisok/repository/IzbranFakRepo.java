package ru.altgtu.spisok.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.altgtu.spisok.entity.IzbranFak;

import java.util.List;
import java.util.Optional;

public interface IzbranFakRepo extends JpaRepository<IzbranFak, Integer> {
    List<IzbranFak> findByUserId(Integer userId);
    Optional<IzbranFak> findByUserIdAndFakultetId(Integer userId, Integer fakultetId);
    @Transactional
    void deleteByUserIdAndFakultetId(Integer userId, Integer fakultetId);
}
