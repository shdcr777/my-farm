package cn.jxufe.controller;

import cn.jxufe.dao.CropStatusDAO;
import cn.jxufe.dao.LandRequireDAO;
import cn.jxufe.dao.SeedTypeDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/dict")
public class DictController {

    @Autowired private SeedTypeDAO seedTypeDAO;
    @Autowired private LandRequireDAO landRequireDAO;
    @Autowired private CropStatusDAO cropStatusDAO;

    @RequestMapping(value = "seedType", method = {RequestMethod.GET, RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public Object getSeedTypes() { return seedTypeDAO.findAll(); }

    @RequestMapping(value = "landRequire", method = {RequestMethod.GET, RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public Object getLandRequires() { return landRequireDAO.findAll(); }

    @RequestMapping(value = "cropStatus", method = {RequestMethod.GET, RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public Object getCropStatus() { return cropStatusDAO.findAll(); }
}
