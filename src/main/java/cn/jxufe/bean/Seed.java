package cn.jxufe.bean;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "t_seed")
public class Seed implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "seed_name")
    private String seedName;      // 种子名称

    private Integer season;       // X季作物

    @Column(name = "seed_level")
    private Integer seedLevel;    // 种子等级

    @Column(name = "type_id")
    private Long typeId;          // 关联种子类型

    private Integer exp;          // 可获经验

    @Column(name = "mature_time")
    private Integer matureTime;   // 每季成熟所需时间(秒)

    private Integer output;       // 每季成熟可获收获(个)

    private Integer price;        // 种子采购价

    @Column(name = "unit_price")
    private Integer unitPrice;    // 每个收获的果实单价

    @Column(name = "land_require_id")
    private Long landRequireId;   // 关联土地需求(字典表)

    private Integer points;       // 每季成熟可获积分

    private String tip;           // 提示信息

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSeedName() { return seedName; }
    public void setSeedName(String seedName) { this.seedName = seedName; }

    public Integer getSeason() { return season; }
    public void setSeason(Integer season) { this.season = season; }

    public Integer getSeedLevel() { return seedLevel; }
    public void setSeedLevel(Integer seedLevel) { this.seedLevel = seedLevel; }

    public Long getTypeId() { return typeId; }
    public void setTypeId(Long typeId) { this.typeId = typeId; }

    public Integer getExp() { return exp; }
    public void setExp(Integer exp) { this.exp = exp; }

    public Integer getMatureTime() { return matureTime; }
    public void setMatureTime(Integer matureTime) { this.matureTime = matureTime; }

    public Integer getOutput() { return output; }
    public void setOutput(Integer output) { this.output = output; }

    public Integer getPrice() { return price; }
    public void setPrice(Integer price) { this.price = price; }

    public Integer getUnitPrice() { return unitPrice; }
    public void setUnitPrice(Integer unitPrice) { this.unitPrice = unitPrice; }

    public Long getLandRequireId() { return landRequireId; }
    public void setLandRequireId(Long landRequireId) { this.landRequireId = landRequireId; }

    public Integer getPoints() { return points; }
    public void setPoints(Integer points) { this.points = points; }

    public String getTip() { return tip; }
    public void setTip(String tip) { this.tip = tip; }
}