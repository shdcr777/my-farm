package cn.jxufe.controller;

import cn.jxufe.bean.EasyUIData;
import cn.jxufe.bean.EasyUIDataPageRequest;
import cn.jxufe.bean.Message;
import cn.jxufe.bean.Seed;
import cn.jxufe.service.SeedService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping(value = "/seed")
public class SeedController {
    @Autowired
    private SeedService seedService;

    @RequestMapping(value = "list", method = {RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public EasyUIData list(@RequestParam(value = "seedName", defaultValue = "") String seedName,
                           EasyUIDataPageRequest pageRequest) {
        return seedService.findBySeedName(seedName, pageRequest);
    }

    @RequestMapping(value = "save", method = {RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public Message save(Seed seed, @RequestParam(defaultValue = "0") Long originalId) {
        return seedService.addOrUpdate(seed, originalId);
    }

    @RequestMapping(value = "delete", method = {RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public Message delete(Seed seed) {
        return seedService.delete(seed);
    }
}
