package com.pojo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Department {
    private Integer id;
    private String deptName;
    private String description;
    private LocalDateTime createTime;
}
