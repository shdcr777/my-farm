package cn.jxufe.controller;

import cn.jxufe.bean.EasyUIData;
import cn.jxufe.bean.EasyUIDataPageRequest;
import cn.jxufe.bean.LandRequire;
import cn.jxufe.bean.Message;
import cn.jxufe.bean.Seed;
import cn.jxufe.dao.LandRequireDAO;
import cn.jxufe.dao.SeedBagDAO;
import cn.jxufe.dao.SeedDAO;
import cn.jxufe.dao.SeedStageDAO;
import cn.jxufe.entity.Player;
import cn.jxufe.entity.SeedBag;
import cn.jxufe.service.ShopService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/shop")
public class ShopController {
    @Autowired
    private ShopService shopService;
    @Autowired
    private SeedDAO seedDAO;
    @Autowired
    private SeedBagDAO seedBagDAO;
    @Autowired
    private SeedStageDAO seedStageDAO;
    @Autowired
    private LandRequireDAO landRequireDAO;

    // 获取所有种子
    @RequestMapping(value = "list", method = {RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public EasyUIData list(@RequestParam(defaultValue = "") String seedName, EasyUIDataPageRequest pageRequest) {
        List<Sort.Order> orders = new ArrayList<>();
        if ("asc".equals(pageRequest.getOrder())) {
            orders.add(new Sort.Order(Sort.Direction.ASC, pageRequest.getSort()));
        } else {
            orders.add(new Sort.Order(Sort.Direction.DESC, pageRequest.getSort()));
        }
        Pageable pageable = PageRequest.of(pageRequest.getPage() - 1, pageRequest.getRows(), Sort.by(orders));
        Page<Seed> pageData;
        if (seedName.isEmpty()) {
            pageData = seedDAO.findAll(pageable);
        } else {
            pageData = seedDAO.findBySeedNameContaining(seedName, pageable);
        }

        EasyUIData result = new EasyUIData();
        result.setTotal(pageData.getTotalElements());
        result.setRows(pageData.getContent());
        return result;
    }

    // 获取当前玩家的种子收纳袋
    @RequestMapping(value = "bag", method = {RequestMethod.GET, RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public List<Map<String, Object>> bag(HttpSession session) {
        Player player = (Player) session.getAttribute("curUser");
        if (player == null) return Collections.emptyList();
        List<SeedBag> bags = seedBagDAO.findByPlayerId(player.getId());
        List<Map<String, Object>> result = new ArrayList<>();
        for (SeedBag bag : bags) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", bag.getId());
            item.put("playerId", bag.getPlayerId());
            item.put("seedId", bag.getSeedId());
            item.put("quantity", bag.getQuantity());
            seedDAO.findById(bag.getSeedId()).ifPresent(seed -> {
                item.put("seedName", seed.getSeedName());
                item.put("price", seed.getPrice());
                item.put("seedLevel", seed.getSeedLevel());
                item.put("season", seed.getSeason());
                item.put("matureTime", seed.getMatureTime());
                item.put("output", seed.getOutput());
                item.put("unitPrice", seed.getUnitPrice());
                item.put("exp", seed.getExp());
                item.put("points", seed.getPoints());
                item.put("tip", seed.getTip());
                item.put("landRequireId", seed.getLandRequireId());
                item.put("typeId", seed.getTypeId());
                if (seed.getLandRequireId() != null) {
                    Optional<LandRequire> lr = landRequireDAO.findById(seed.getLandRequireId());
                    lr.ifPresent(l -> item.put("landRequireName", l.getName()));
                }
            });
            result.add(item);
        }
        return result;
    }

    // 获取所有种子
    @RequestMapping(value = "allSeeds", method = {RequestMethod.GET, RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public List<Seed> allSeeds() {
        return seedDAO.findAll();
    }

    // 获取每个种子的成熟阶段编号
    @RequestMapping(value = "matureStages", method = {RequestMethod.GET, RequestMethod.POST}, produces = {MediaType.APPLICATION_JSON_VALUE})
    @ResponseBody
    public Map<Long, Integer> matureStages() {
        Map<Long, Integer> map = new HashMap<>();
        List<Seed> seeds = seedDAO.findAll();
        for (Seed seed : seeds) {
            seedStageDAO.findBySeedIdOrderByStageAsc(seed.getId()).stream()
                .filter(s -> s.getStatusId() != null && s.getStatusId() == 3)
                .findFirst()
                .ifPresent(stage -> map.put(seed.getId(), stage.getStage()));
        }
        return map;
    }

    // 购买种子
    @RequestMapping(value = "buy", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Message buy(HttpSession session, @RequestBody Map<String, Object> params) {
        Player player = (Player) session.getAttribute("curUser");
        if (player == null) {
            Message msg = new Message();
            msg.setCode(-1);
            msg.setMsg("请先切换选择一个玩家");
            return msg;
        }
        long seedId = Long.parseLong(params.get("seedId").toString());
        int quantity = Integer.parseInt(params.get("quantity").toString());
        return shopService.buySeed(player, seedId, quantity);
    }
}
