package cn.jxufe.bean;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EasyUIDataPageRequest {
    private int page = 1;
    private int rows = 1;
    private String sort = "id";
    private String order = "asc";
}
