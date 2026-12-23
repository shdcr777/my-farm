package cn.jxufe.service;

import cn.jxufe.bean.Message;
import cn.jxufe.entity.Player;

public interface ShopService {
    Message buySeed(Player player, long seedId, int quantity);
}
