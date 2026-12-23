package cn.jxufe.imp;

import cn.jxufe.bean.Message;
import cn.jxufe.entity.Player;
import cn.jxufe.service.FarmService;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class FarmServiceImp implements FarmService {
    public static Logger logger = LoggerFactory.getLogger(FarmServiceImp.class);

    @Override
    public Message setCurUser(HttpSession session, Player player) {
        Message message = new Message();
        try {
            session.setAttribute("curUser", player);
            message.setCode(0);
            message.setMsg("当前玩家已切换为：" + player.getNickname());
            message.setData(player);
        } catch (Exception e) {
            message.setCode(-1);
            message.setMsg("切换失败");
            logger.error(e.getMessage(), e);
        }
        return message;
    }

    @Override
    public Player getCurUser(HttpSession session) {
        return (Player) session.getAttribute("curUser");
    }
}
