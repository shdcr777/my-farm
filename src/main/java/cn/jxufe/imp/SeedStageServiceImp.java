package cn.jxufe.imp;

import cn.jxufe.bean.Message;
import cn.jxufe.bean.SeedStage;
import cn.jxufe.dao.SeedStageDAO;
import cn.jxufe.service.SeedStageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SeedStageServiceImp implements SeedStageService {
    public static Logger logger = LoggerFactory.getLogger(SeedStageServiceImp.class);

    @Autowired
    SeedStageDAO seedStageDAO;

    @Override
    public List<SeedStage> findBySeedId(Long seedId) {
        return seedStageDAO.findBySeedIdOrderByStageAsc(seedId);
    }

    @Override
    public Message save(SeedStage seedStage) {
        Message message = new Message();
        message.setData(seedStage);
        try {
            message.setData(seedStageDAO.save(seedStage));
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
    public Message delete(SeedStage seedStage) {
        Message message = new Message();
        message.setData(seedStage);
        try {
            seedStageDAO.delete(seedStage);
            message.setCode(0);
            message.setMsg("删除成功");
        } catch (Exception e) {
            message.setCode(-1);
            message.setMsg("删除失败");
            logger.error(e.getMessage(), e);
        }
        return message;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public Message saveAll(Long seedId, java.util.List<SeedStage> stages) {
        Message message = new Message();
        try {
            // 先删除该种子所有旧阶段
            seedStageDAO.deleteBySeedId(seedId);
            // 再逐一保存新阶段（stage序号从页面传入）
            for (int i = 0; i < stages.size(); i++) {
                SeedStage s = stages.get(i);
                s.setId(null); // 强制新增
                s.setSeedId(seedId);
                seedStageDAO.save(s);
            }
            message.setCode(0);
            message.setMsg("全部保存成功（共" + stages.size() + "个阶段）");
        } catch (Exception e) {
            message.setCode(-1);
            message.setMsg("保存失败: " + e.getMessage());
            logger.error(e.getMessage(), e);
        }
        return message;
    }
}
