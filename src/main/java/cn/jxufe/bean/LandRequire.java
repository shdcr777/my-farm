package cn.jxufe.bean;
import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "t_land_require")
public class LandRequire implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}