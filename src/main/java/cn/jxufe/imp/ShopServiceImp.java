package cn.jxufe.imp;

import cn.jxufe.bean.Message;
import cn.jxufe.bean.Seed;
import cn.jxufe.dao.PlayerDAO;
import cn.jxufe.dao.SeedBagDAO;
import cn.jxufe.dao.SeedDAO;
import cn.jxufe.entity.Player;
import cn.jxufe.entity.SeedBag;
import cn.jxufe.service.ShopService;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ShopServiceImp implements ShopService {
    public static Logger logger = LoggerFactory.getLogger(ShopServiceImp.class);

    @Autowired
    SeedDAO seedDAO;
    @Autowired
    PlayerDAO playerDAO;
    @Autowired
    SeedBagDAO seedBagDAO;

    @Override
    @Transactional
    public Message buySeed(Player player, long seedId, int quantity) {
        Message message = new Message();
        try {
            Optional<Seed> optSeed = seedDAO.findById(seedId);
            if (optSeed.isEmpty()) {
                message.setCode(-1);
                message.setMsg("种子不存在");
                return message;
            }
            Seed seed = optSeed.get();

            // 检查金币是否足够
            int totalCost = seed.getPrice() * quantity;
            if (player.getGold() < totalCost) {
                message.setCode(-1);
                message.setMsg("金币不足！需要 " + totalCost + " 金币，当前只有 " + player.getGold() + " 金币");
                return message;
            }

            // 扣金币
            player.setGold(player.getGold() - totalCost);
            playerDAO.save(player);

            // 加入收纳袋（已存在则增加数量）
            SeedBag bag = seedBagDAO.findByPlayerIdAndSeedId(player.getId(), seedId);
            if (bag != null) {
                bag.setQuantity(bag.getQuantity() + quantity);
                seedBagDAO.save(bag);
            } else {
                bag = new SeedBag();
                bag.setPlayerId(player.getId());
                bag.setSeedId(seedId);
                bag.setQuantity(quantity);
                seedBagDAO.save(bag);
            }

            message.setCode(0);
            message.setMsg("购买成功！花费 " + totalCost + " 金币购买了 " + quantity + " 个" + seed.getSeedName());
            message.setData(player);
        } catch (Exception e) {
            message.setCode(-1);
            message.setMsg("购买失败: " + e.getMessage());
            logger.error(e.getMessage(), e);
        }
        return message;
    }
}
