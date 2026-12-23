package cn.jxufe.bean;

import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class EasyUIData {
    private long total = 0;
    private List<?> rows = new ArrayList<>();
}
