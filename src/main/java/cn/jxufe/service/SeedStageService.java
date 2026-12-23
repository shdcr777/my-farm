package cn.jxufe.service;

import cn.jxufe.bean.Message;
import cn.jxufe.bean.SeedStage;
import java.util.List;

public interface SeedStageService {
    List<SeedStage> findBySeedId(Long seedId);
    Message save(SeedStage seedStage);
    Message delete(SeedStage seedStage);
    Message saveAll(Long seedId, List<SeedStage> stages);
}
