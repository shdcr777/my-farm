package cn.jxufe.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "T_FarmLand")
@Getter
@Setter
public class FarmLand extends EntityID {
    private long playerId;
    private int landIndex;       // 土地位置 1-6
    private int landType;        // 1=黄土地, 2=黑土地, 3=红土地, 4=金土地
    private Long seedId;         // 种植的种子ID，空表示空地
    private int currentStage;    // 当前生长阶段序号(对应t_seed_stage.stage)
    private int growTimeElapsed; // 当前阶段已过秒数
    private boolean hasWorm;     // 是否有虫害
    private int currentSeason;   // 当前第几季(从1开始)
    private Long statusId;       // 作物状态ID: 1=种子阶段,2=生长阶段,3=成熟阶段,4=枯草期
    private java.time.LocalDateTime lastUpdateTime;  // 最后一次更新时间
    private boolean yieldReduced; // 当前阶段是否因虫害已减产
}
