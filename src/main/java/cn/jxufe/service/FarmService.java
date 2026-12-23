package cn.jxufe.service;

import cn.jxufe.bean.Message;
import cn.jxufe.entity.Player;
import jakarta.servlet.http.HttpSession;

public interface FarmService {
    Message setCurUser(HttpSession session, Player player);
    Player getCurUser(HttpSession session);
}
