package com.pojo;

import lombok.Data;

@Data
public class Doctor {
    private Integer id;
    private Integer userId;
    private Integer deptId;
    private String title;
    private String introduction;
}
