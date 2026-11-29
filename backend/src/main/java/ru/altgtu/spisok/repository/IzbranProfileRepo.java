package ru.altgtu.spisok.repository;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.altgtu.spisok.entity.IzbranProfile;

import java.util.List;
import java.util.Optional;

public interface IzbranProfileRepo extends JpaRepository<IzbranProfile, Integer> {
    List<IzbranProfile> findByUserId(Integer userId);
    Optional<IzbranProfile> findByUserIdAndProfileId(Integer userId, Integer profileId);
    void deleteByUserIdAndProfileId(Integer userId, Integer profileId);
}
