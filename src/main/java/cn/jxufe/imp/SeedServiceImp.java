package cn.jxufe.imp;

import cn.jxufe.bean.EasyUIData;
import cn.jxufe.bean.EasyUIDataPageRequest;
import cn.jxufe.bean.Message;
import cn.jxufe.bean.Seed;
import cn.jxufe.dao.SeedDAO;
import cn.jxufe.service.SeedService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class SeedServiceImp implements SeedService {
    public static Logger logger = LoggerFactory.getLogger(SeedServiceImp.class);

    @Autowired
    SeedDAO seedDAO;

    @PersistenceContext
    EntityManager em;

    @Override
    public EasyUIData findBySeedName(String seedName, EasyUIDataPageRequest pageRequest) {
        List<Sort.Order> orders = new ArrayList<>();
        if (pageRequest.getOrder().equals("asc")) {
            orders.add(new Sort.Order(Sort.Direction.ASC, pageRequest.getSort()));
        } else {
            orders.add(new Sort.Order(Sort.Direction.DESC, pageRequest.getSort()));
        }
        Pageable pageable = PageRequest.of(pageRequest.getPage() - 1, pageRequest.getRows(), Sort.by(orders));

        Page<Seed> pageData;
        if (seedName == null || seedName.trim().isEmpty()) {
            pageData = seedDAO.findAll(pageable);
        } else {
            pageData = seedDAO.findBySeedNameContaining(seedName.trim(), pageable);
        }

        EasyUIData result = new EasyUIData();
        result.setTotal(pageData.getTotalElements());
        result.setRows(pageData.getContent());
        return result;
    }

    @Override
    @Transactional
    public Message addOrUpdate(Seed seed, Long originalId) {
        Message message = new Message();
        message.setData(seed);
        try {
            Long newId = seed.getId();

            // 情况1：用户修改了ID（originalId > 0 且不等于新ID）
            if (originalId != null && originalId > 0 && !originalId.equals(newId)) {
                // 先删除旧记录
                seedDAO.deleteById(originalId);
                em.flush();
                // 强制插入新ID
                nativeInsert(seed, newId);
                Seed saved = seedDAO.findById(newId).orElse(seed);
                message.setData(saved);
            }
            // 情况2：用户指定了自定义ID 且数据库中不存在 → 用原生SQL强制插入
            else if (newId != null && newId > 0 && !seedDAO.existsById(newId)) {
                nativeInsert(seed, newId);
                Seed saved = seedDAO.findById(newId).orElse(seed);
                message.setData(saved);
            }
            // 情况3：自动生成ID
            else if (newId == null || newId == 0) {
                seed.setId(null);
                message.setData(seedDAO.save(seed));
            }
            // 情况4：更新已有记录（ID未变）
            else {
                message.setData(seedDAO.save(seed));
            }
            message.setCode(0);
            message.setMsg("保存成功");
        } catch (Exception e) {
            message.setCode(-1);
            message.setMsg("保存失败: " + e.getMessage());
            logger.error(e.getMessage(), e);
        }
        return message;
    }

    private void nativeInsert(Seed seed, Long id) {
        em.createNativeQuery(
            "INSERT INTO t_seed (id, seed_name, season, seed_level, type_id, exp, mature_time, " +
            "output, price, unit_price, land_require_id, points, tip) " +
            "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)"
        )
        .setParameter(1, id)
        .setParameter(2, seed.getSeedName())
        .setParameter(3, seed.getSeason())
        .setParameter(4, seed.getSeedLevel())
        .setParameter(5, seed.getTypeId())
        .setParameter(6, seed.getExp())
        .setParameter(7, seed.getMatureTime())
        .setParameter(8, seed.getOutput())
        .setParameter(9, seed.getPrice())
        .setParameter(10, seed.getUnitPrice())
        .setParameter(11, seed.getLandRequireId())
        .setParameter(12, seed.getPoints())
        .setParameter(13, seed.getTip())
        .executeUpdate();
    }

    @Override
    public Message delete(Seed seed) {
        Message message = new Message();
        message.setData(seed);
        try {
            seedDAO.delete(seed);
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
