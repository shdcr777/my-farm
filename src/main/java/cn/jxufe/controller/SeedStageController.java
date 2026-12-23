package cn.jxufe.controller;

import cn.jxufe.bean.Message;
import cn.jxufe.bean.SeedStage;
import cn.jxufe.service.SeedStageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping(value = "/seedStage")
public class SeedStageController {
    @Autowired
    private SeedStageService seedStageService;

    @RequestMapping(value = "list", method = {RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public List<SeedStage> list(@RequestParam Long seedId) {
        return seedStageService.findBySeedId(seedId);
    }

    @RequestMapping(value = "save", method = {RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public Message save(SeedStage seedStage, @RequestParam(required = false) Long seedId) {
        if (seedStage.getSeedId() == null && seedId != null) {
            seedStage.setSeedId(seedId);
        }
        return seedStageService.save(seedStage);
    }

    @RequestMapping(value = "delete", method = {RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public Message delete(SeedStage seedStage) {
        return seedStageService.delete(seedStage);
    }

    @RequestMapping(value = "saveAll", method = {RequestMethod.POST},
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    consumes = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public Message saveAll(@RequestParam Long seedId, @RequestBody List<SeedStage> stages) {
        return seedStageService.saveAll(seedId, stages);
    }
}
