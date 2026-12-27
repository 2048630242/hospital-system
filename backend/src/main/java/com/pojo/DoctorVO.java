package com.pojo;

import lombok.Data;

@Data
public class DoctorVO {
    private Integer id;
    private String name;
    private String title;
    private Integer deptId;
    private String deptName;
    private String introduction;
}
