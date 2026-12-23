package cn.jxufe.dao;

import cn.jxufe.bean.SeedStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SeedStageDAO extends JpaRepository<SeedStage, Long> {
    List<SeedStage> findBySeedIdOrderByStageAsc(Long seedId);
    void deleteBySeedId(Long seedId);
}
