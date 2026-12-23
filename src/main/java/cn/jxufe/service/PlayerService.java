package cn.jxufe.service;

import cn.jxufe.bean.EasyUIData;
import cn.jxufe.bean.EasyUIDataPageRequest;
import cn.jxufe.bean.Message;
import cn.jxufe.entity.Player;

public interface PlayerService {
    EasyUIData findByNickname(String nickname, EasyUIDataPageRequest pageRequest);
    Message addOrUpdate(Player player);
    Message delete(Player player);
}
