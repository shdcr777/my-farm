package cn.jxufe.dao;

import cn.jxufe.entity.SeedBag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SeedBagDAO extends JpaRepository<SeedBag, Long> {
    SeedBag findByPlayerIdAndSeedId(long playerId, long seedId);
    List<SeedBag> findByPlayerId(long playerId);
}
