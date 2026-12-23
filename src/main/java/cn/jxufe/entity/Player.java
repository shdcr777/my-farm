package cn.jxufe.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "T_Player")
@Getter
@Setter
public class Player extends EntityID {
    private String nickname;
    private int gold;
    private int score;
    private int exp;
    private String headImg;
}
