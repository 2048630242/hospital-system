package com.pojo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class User {
    private Integer id;//主键ID
    private String username;//账号
    private String password;//密码
    private String name;//姓名
    private String phone;//手机号
    private String role;//角色 PATIENT/DOCTOR/ADMIN
    private LocalDateTime createTime;//创建时间
}
