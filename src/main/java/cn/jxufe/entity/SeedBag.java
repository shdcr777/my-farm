package cn.jxufe.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "T_SeedBag")
@Getter
@Setter
public class SeedBag extends EntityID {
    private long playerId;
    private long seedId;
    private int quantity;
}
