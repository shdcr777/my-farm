package cn.jxufe.service;

import cn.jxufe.bean.EasyUIData;
import cn.jxufe.bean.EasyUIDataPageRequest;
import cn.jxufe.bean.Message;
import cn.jxufe.bean.Seed;

public interface SeedService {
    EasyUIData findBySeedName(String seedName, EasyUIDataPageRequest pageRequest);
    Message addOrUpdate(Seed seed, Long originalId);
    Message delete(Seed seed);
}
