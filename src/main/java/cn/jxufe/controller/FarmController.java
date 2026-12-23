package cn.jxufe.controller;

import cn.jxufe.bean.Message;
import cn.jxufe.entity.Player;
import cn.jxufe.service.FarmService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/farm")
public class FarmController {
    @Autowired
    private FarmService farmService;

    @RequestMapping(value = "setCurUser", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Message setCurUser(HttpSession session, @RequestBody Player player) {
        return farmService.setCurUser(session, player);
    }

    @RequestMapping(value = "getCurUser", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Player getCurUser(HttpSession session) {
        return farmService.getCurUser(session);
    }
}
