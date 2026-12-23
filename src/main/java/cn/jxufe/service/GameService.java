package cn.jxufe.service;

import cn.jxufe.bean.Message;
import cn.jxufe.entity.FarmLand;
import jakarta.servlet.http.HttpSession;
import java.util.List;

public interface GameService {
    List<FarmLand> getFarmLands(long playerId);
    Message actionPlant(int landIndex, long seedId, HttpSession session);
    Message actionKillWorm(int landIndex, HttpSession session);
    Message actionHarvest(int landIndex, HttpSession session);
    Message actionCleanLand(int landIndex, HttpSession session);
}
