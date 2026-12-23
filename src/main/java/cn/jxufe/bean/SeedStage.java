package cn.jxufe.bean;
import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "t_seed_stage")
public class SeedStage implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "seed_id")
    private Long seedId;
    private Integer stage;
    private String title;
    @Column(name = "grow_time")
    private Integer growTime;
    @Column(name = "bug_ratio")
    private Double bugRatio;
    private Integer width;
    private Integer height;
    @Column(name = "offset_x")
    private Integer offsetX;
    @Column(name = "offset_y")
    private Integer offsetY;
    @Column(name = "status_id")
    private Long statusId;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSeedId() { return seedId; }
    public void setSeedId(Long seedId) { this.seedId = seedId; }
    public Integer getStage() { return stage; }
    public void setStage(Integer stage) { this.stage = stage; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Integer getGrowTime() { return growTime; }
    public void setGrowTime(Integer growTime) { this.growTime = growTime; }
    public Double getBugRatio() { return bugRatio; }
    public void setBugRatio(Double bugRatio) { this.bugRatio = bugRatio; }
    public Integer getWidth() { return width; }
    public void setWidth(Integer width) { this.width = width; }
    public Integer getHeight() { return height; }
    public void setHeight(Integer height) { this.height = height; }
    public Integer getOffsetX() { return offsetX; }
    public void setOffsetX(Integer offsetX) { this.offsetX = offsetX; }
    public Integer getOffsetY() { return offsetY; }
    public void setOffsetY(Integer offsetY) { this.offsetY = offsetY; }
    public Long getStatusId() { return statusId; }
    public void setStatusId(Long statusId) { this.statusId = statusId; }
}