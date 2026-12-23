package cn.jxufe.imp;

import cn.jxufe.bean.Message;
import cn.jxufe.bean.Seed;
import cn.jxufe.bean.SeedStage;
import cn.jxufe.dao.*;
import cn.jxufe.entity.FarmLand;
import cn.jxufe.entity.Player;
import cn.jxufe.entity.SeedBag;
import cn.jxufe.service.GameService;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class GameServiceImp implements GameService {
    public static Logger logger = LoggerFactory.getLogger(GameServiceImp.class);

    @Autowired private FarmLandDAO farmLandDAO;
    @Autowired private SeedDAO seedDAO;
    @Autowired private SeedStageDAO seedStageDAO;
    @Autowired private SeedBagDAO seedBagDAO;
    @Autowired private PlayerDAO playerDAO;

    private final Random random = new Random();

    @Override
    public List<FarmLand> getFarmLands(long playerId) {
        ensureLandsExist(playerId);
        List<FarmLand> lands = farmLandDAO.findByPlayerId(playerId);
        for (FarmLand land : lands) {
            if (land.getSeedId() != null && land.getStatusId() != null && land.getStatusId() != 4) {
                checkAndAdvanceStage(land);
            }
        }
        farmLandDAO.saveAll(lands);
        return lands;
    }

    private void ensureLandsExist(long playerId) {
        // 4种土地，每种5块，共20块。landIndex: 1-5黄, 6-10黑, 11-15红, 16-20金
        // 土地类型：1=金, 2=红, 3=黑, 4=黄
        for (int i = 1; i <= 20; i++) {
            FarmLand exist = farmLandDAO.findByPlayerIdAndLandIndex(playerId, i);
            int correctType;
            if (i <= 5) correctType = 4;
            else if (i <= 10) correctType = 3;
            else if (i <= 15) correctType = 2;
            else correctType = 1;
            if (exist == null) {
                FarmLand land = new FarmLand();
                land.setPlayerId(playerId);
                land.setLandIndex(i);
                land.setLandType(correctType);
                land.setStatusId(0L);
                land.setLastUpdateTime(LocalDateTime.now());
                farmLandDAO.save(land);
            } else if (exist.getLandType() != correctType) {
                exist.setLandType(correctType);
                farmLandDAO.save(exist);
            }
        }
        // 清理可能残留的旧数据
        List<FarmLand> all = farmLandDAO.findByPlayerId(playerId);
        for (FarmLand l : all) {
            if (l.getLandIndex() > 20) farmLandDAO.delete(l);
        }
    }

    private void checkAndAdvanceStage(FarmLand land) {
        if (land.getLastUpdateTime() == null) {
            land.setLastUpdateTime(LocalDateTime.now());
            return;
        }
        List<SeedStage> stages = seedStageDAO.findBySeedIdOrderByStageAsc(land.getSeedId());
        SeedStage currentStage = null;
        for (SeedStage s : stages) {
            if (s.getStage() == land.getCurrentStage()) { currentStage = s; break; }
        }
        if (currentStage == null) return;

        long elapsedSeconds = java.time.Duration.between(land.getLastUpdateTime(), LocalDateTime.now()).getSeconds();
        int growTime = currentStage.getGrowTime() != null ? currentStage.getGrowTime() : 10;

        while (elapsedSeconds >= growTime && land.getStatusId() != null && land.getStatusId() != 4) {
            elapsedSeconds -= growTime;

            if (land.isHasWorm() && !land.isYieldReduced()) {
                land.setYieldReduced(true);
            }

            int nextStage = land.getCurrentStage() + 1;
            SeedStage next = null;
            for (SeedStage s : stages) {
                if (s.getStage() == nextStage) { next = s; break; }
            }

            if (next != null) {
                land.setCurrentStage(nextStage);
                land.setStatusId(next.getStatusId());
                land.setGrowTimeElapsed(0);
                land.setHasWorm(false);
                land.setYieldReduced(false);
                land.setLastUpdateTime(LocalDateTime.now());

                if (next.getBugRatio() != null && random.nextDouble() < next.getBugRatio()) {
                    land.setHasWorm(true);
                }
                currentStage = next;
                growTime = currentStage.getGrowTime() != null ? currentStage.getGrowTime() : 10;
            } else {
                break;
            }
        }
        land.setLastUpdateTime(LocalDateTime.now().minusSeconds(elapsedSeconds));
    }

    @Override
    @Transactional
    public Message actionPlant(int landIndex, long seedId, HttpSession session) {
        Message msg = new Message();
        Player player = (Player) session.getAttribute("curUser");
        if (player == null) { msg.setCode(-1); msg.setMsg("请先选择玩家"); return msg; }
        player = playerDAO.findById(player.getId()).orElse(null);
        if (player == null) { msg.setCode(-1); msg.setMsg("玩家不存在"); return msg; }

        FarmLand land = farmLandDAO.findByPlayerIdAndLandIndex(player.getId(), landIndex);
        if (land == null) { msg.setCode(-1); msg.setMsg("土地不存在"); return msg; }
        if (land.getSeedId() != null) { msg.setCode(-1); msg.setMsg("该土地已种植作物"); return msg; }

        Optional<Seed> optSeed = seedDAO.findById(seedId);
        if (optSeed.isEmpty()) { msg.setCode(-1); msg.setMsg("种子不存在"); return msg; }
        Seed seed = optSeed.get();

        if (seed.getLandRequireId() != null && seed.getLandRequireId().longValue() != land.getLandType()) {
            msg.setCode(-1); msg.setMsg("该种子不满足当前土地类型要求"); return msg;
        }

        SeedBag bag = seedBagDAO.findByPlayerIdAndSeedId(player.getId(), seedId);
        if (bag == null || bag.getQuantity() <= 0) {
            msg.setCode(-1); msg.setMsg("收纳袋中没有该种子"); return msg;
        }

        bag.setQuantity(bag.getQuantity() - 1);
        seedBagDAO.save(bag);

        List<SeedStage> stages = seedStageDAO.findBySeedIdOrderByStageAsc(seedId);
        if (stages.isEmpty()) { msg.setCode(-1); msg.setMsg("该种子没有配置生长阶段"); return msg; }
        SeedStage firstStage = stages.get(0);

        land.setSeedId(seedId);
        land.setCurrentStage(firstStage.getStage());
        land.setStatusId(firstStage.getStatusId());
        land.setGrowTimeElapsed(0);
        land.setHasWorm(false);
        land.setCurrentSeason(1);
        land.setYieldReduced(false);
        land.setLastUpdateTime(LocalDateTime.now());
        farmLandDAO.save(land);

        msg.setCode(0);
        msg.setMsg("播种成功！种下了" + seed.getSeedName());
        msg.setData(land);
        return msg;
    }

    @Override
    @Transactional
    public Message actionKillWorm(int landIndex, HttpSession session) {
        Message msg = new Message();
        Player player = (Player) session.getAttribute("curUser");
        if (player == null) { msg.setCode(-1); msg.setMsg("请先选择玩家"); return msg; }
        player = playerDAO.findById(player.getId()).orElse(null);
        if (player == null) { msg.setCode(-1); msg.setMsg("玩家不存在"); return msg; }

        FarmLand land = farmLandDAO.findByPlayerIdAndLandIndex(player.getId(), landIndex);
        if (land == null) { msg.setCode(-1); msg.setMsg("土地不存在"); return msg; }
        if (!land.isHasWorm()) { msg.setCode(-1); msg.setMsg("该土地没有虫害"); return msg; }

        land.setHasWorm(false);
        farmLandDAO.save(land);

        player.setExp(player.getExp() + 2);
        player.setGold(player.getGold() + 1);
        player.setScore(player.getScore() + 2);
        playerDAO.save(player);
        session.setAttribute("curUser", player);

        msg.setCode(0);
        msg.setMsg("除虫成功！经验+2，金币+1，积分+2");
        msg.setData(land);
        return msg;
    }

    @Override
    @Transactional
    public Message actionHarvest(int landIndex, HttpSession session) {
        Message msg = new Message();
        Player player = (Player) session.getAttribute("curUser");
        if (player == null) { msg.setCode(-1); msg.setMsg("请先选择玩家"); return msg; }
        player = playerDAO.findById(player.getId()).orElse(null);
        if (player == null) { msg.setCode(-1); msg.setMsg("玩家不存在"); return msg; }

        FarmLand land = farmLandDAO.findByPlayerIdAndLandIndex(player.getId(), landIndex);
        if (land == null) { msg.setCode(-1); msg.setMsg("土地不存在"); return msg; }
        if (land.getSeedId() == null || land.getStatusId() == null || land.getStatusId() != 3) {
            msg.setCode(-1); msg.setMsg("该土地上的作物尚未成熟"); return msg;
        }

        Optional<Seed> optSeed = seedDAO.findById(land.getSeedId());
        if (optSeed.isEmpty()) { msg.setCode(-1); msg.setMsg("种子数据异常"); return msg; }
        Seed seed = optSeed.get();

        int expGain = seed.getExp() != null ? seed.getExp() : 0;
        int goldGain = (seed.getOutput() != null ? seed.getOutput() : 1) * (seed.getUnitPrice() != null ? seed.getUnitPrice() : 1);
        int scoreGain = seed.getPoints() != null ? seed.getPoints() : 0;

        if (land.isYieldReduced()) {
            int reduce = 1 + random.nextInt(2);
            goldGain = Math.max(0, goldGain - reduce * (seed.getUnitPrice() != null ? seed.getUnitPrice() : 1));
        }

        player.setExp(player.getExp() + expGain);
        player.setGold(player.getGold() + goldGain);
        player.setScore(player.getScore() + scoreGain);
        playerDAO.save(player);
        session.setAttribute("curUser", player);

        land.setStatusId(4L);
        land.setHasWorm(false);
        land.setLastUpdateTime(LocalDateTime.now());
        farmLandDAO.save(land);

        msg.setCode(0);
        msg.setMsg("收获成功！经验+" + expGain + "，金币+" + goldGain + "，积分+" + scoreGain);
        msg.setData(land);
        return msg;
    }

    @Override
    @Transactional
    public Message actionCleanLand(int landIndex, HttpSession session) {
        Message msg = new Message();
        Player player = (Player) session.getAttribute("curUser");
        if (player == null) { msg.setCode(-1); msg.setMsg("请先选择玩家"); return msg; }
        player = playerDAO.findById(player.getId()).orElse(null);
        if (player == null) { msg.setCode(-1); msg.setMsg("玩家不存在"); return msg; }

        FarmLand land = farmLandDAO.findByPlayerIdAndLandIndex(player.getId(), landIndex);
        if (land == null) { msg.setCode(-1); msg.setMsg("土地不存在"); return msg; }
        if (land.getStatusId() == null || land.getStatusId() != 4) {
            msg.setCode(-1); msg.setMsg("该土地没有枯草需要清除"); return msg;
        }

        Optional<Seed> optSeed = seedDAO.findById(land.getSeedId());
        if (optSeed.isEmpty()) { msg.setCode(-1); msg.setMsg("种子数据异常"); return msg; }
        Seed seed = optSeed.get();
        int totalSeasons = seed.getSeason() != null ? seed.getSeason() : 1;

        if (land.getCurrentSeason() < totalSeasons) {
            land.setCurrentSeason(land.getCurrentSeason() + 1);
            List<SeedStage> stages = seedStageDAO.findBySeedIdOrderByStageAsc(seed.getId());
            if (!stages.isEmpty()) {
                SeedStage firstStage = stages.get(0);
                land.setCurrentStage(firstStage.getStage());
                land.setStatusId(firstStage.getStatusId());
            }
            land.setGrowTimeElapsed(0);
            land.setHasWorm(false);
            land.setYieldReduced(false);
            land.setLastUpdateTime(LocalDateTime.now());
            msg.setMsg("除枯草成功！进入第" + land.getCurrentSeason() + "季");
        } else {
            land.setSeedId(null);
            land.setCurrentStage(0);
            land.setGrowTimeElapsed(0);
            land.setHasWorm(false);
            land.setCurrentSeason(0);
            land.setStatusId(0L);
            land.setYieldReduced(false);
            land.setLastUpdateTime(LocalDateTime.now());
            msg.setMsg("除枯草成功！土地已清空");
        }
        farmLandDAO.save(land);

        player.setExp(player.getExp() + 5);
        player.setScore(player.getScore() + 5);
        playerDAO.save(player);
        session.setAttribute("curUser", player);

        msg.setCode(0);
        msg.setData(land);
        return msg;
    }
}
