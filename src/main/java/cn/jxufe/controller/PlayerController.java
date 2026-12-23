package cn.jxufe.controller;

import cn.jxufe.bean.EasyUIData;
import cn.jxufe.bean.EasyUIDataPageRequest;
import cn.jxufe.bean.Message;
import cn.jxufe.entity.Player;
import cn.jxufe.service.PlayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping(value = "/player")
public class PlayerController {
    @Autowired
    private PlayerService playerService;

    @RequestMapping(value = "list", method = {RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public EasyUIData list(@RequestParam(value = "nickname", defaultValue = "") String nickname,
                           EasyUIDataPageRequest pageRequest) {
        return playerService.findByNickname(nickname, pageRequest);
    }

    @RequestMapping(value = "save", method = {RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public Message save(Player player) {
        return playerService.addOrUpdate(player);
    }

    @RequestMapping(value = "delete", method = {RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public Message delete(Player player) {
        return playerService.delete(player);
    }
}
