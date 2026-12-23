package cn.jxufe.imp;

import cn.jxufe.bean.EasyUIData;
import cn.jxufe.bean.EasyUIDataPageRequest;
import cn.jxufe.bean.Message;
import cn.jxufe.dao.PlayerDAO;
import cn.jxufe.entity.Player;
import cn.jxufe.service.PlayerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PlayerServiceImp implements PlayerService {
    public static Logger logger = LoggerFactory.getLogger(PlayerServiceImp.class);

    @Autowired
    PlayerDAO playerDAO;

    @Override
    public EasyUIData findByNickname(String nickname, EasyUIDataPageRequest pageRequest) {
        List<Sort.Order> orders = new ArrayList<>();
        if (pageRequest.getOrder().equals("asc")) {
            orders.add(new Sort.Order(Sort.Direction.ASC, pageRequest.getSort()));
        } else {
            orders.add(new Sort.Order(Sort.Direction.DESC, pageRequest.getSort()));
        }
        Pageable pageable = PageRequest.of(pageRequest.getPage() - 1, pageRequest.getRows(), Sort.by(orders));

        Page<Player> pageData;
        if (nickname == null || nickname.trim().isEmpty()) {
            pageData = playerDAO.findAll(pageable);
        } else {
            pageData = playerDAO.findByNicknameContaining(nickname.trim(), pageable);
        }

        EasyUIData result = new EasyUIData();
        result.setTotal(pageData.getTotalElements());
        result.setRows(pageData.getContent());
        return result;
    }

    @Override
    public Message addOrUpdate(Player player) {
        Message message = new Message();
        message.setData(player);
        try {
            message.setData(playerDAO.save(player));
            message.setCode(0);
            message.setMsg("保存成功");
        } catch (Exception e) {
            message.setCode(-1);
            message.setMsg("保存失败");
            logger.error(e.getMessage(), e);
        }
        return message;
    }

    @Override
    public Message delete(Player player) {
        Message message = new Message();
        message.setData(player);
        try {
            playerDAO.delete(player);
            message.setCode(0);
            message.setMsg("删除成功");
        } catch (Exception e) {
            message.setCode(-1);
            message.setMsg("删除失败");
            logger.error(e.getMessage(), e);
        }
        return message;
    }
}
