package cn.jxufe.controller;

import cn.jxufe.bean.Message;
import cn.jxufe.bean.SeedStage;
import cn.jxufe.dao.SeedStageDAO;
import cn.jxufe.entity.FarmLand;
import cn.jxufe.entity.Player;
import cn.jxufe.service.GameService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/game")
public class GameController {

    @Autowired
    private GameService gameService;
    @Autowired
    private SeedStageDAO seedStageDAO;
    
    @RequestMapping(value = "stagePositions", method = {RequestMethod.GET, RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public List<SeedStage> stagePositions() {
        return seedStageDAO.findAll();
    }
    
    @RequestMapping(value = "lands", method = {RequestMethod.GET, RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public List<FarmLand> lands(HttpSession session) {
        Player player = (Player) session.getAttribute("curUser");
        if (player == null) return List.of();
        return gameService.getFarmLands(player.getId());
    }

    // 播种
    @RequestMapping(value = "plant", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Message plant(@RequestParam int landIndex, @RequestParam long seedId, HttpSession session) {
        return gameService.actionPlant(landIndex, seedId, session);
    }

    // 除虫
    @RequestMapping(value = "killWorm", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Message killWorm(@RequestParam int landIndex, HttpSession session) {
        return gameService.actionKillWorm(landIndex, session);
    }

    // 收获
    @RequestMapping(value = "harvest", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Message harvest(@RequestParam int landIndex, HttpSession session) {
        return gameService.actionHarvest(landIndex, session);
    }

    // 除枯草
    @RequestMapping(value = "cleanLand", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Message cleanLand(@RequestParam int landIndex, HttpSession session) {
        return gameService.actionCleanLand(landIndex, session);
    }
}
