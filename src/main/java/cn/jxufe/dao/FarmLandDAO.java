package cn.jxufe.dao;

import cn.jxufe.entity.FarmLand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FarmLandDAO extends JpaRepository<FarmLand, Long> {
    List<FarmLand> findByPlayerId(long playerId);
    FarmLand findByPlayerIdAndLandIndex(long playerId, int landIndex);
    List<FarmLand> findByPlayerIdAndSeedIdIsNotNull(long playerId);
}
