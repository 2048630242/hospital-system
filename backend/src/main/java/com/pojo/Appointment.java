package com.pojo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Appointment {
    private Integer id;
    private Integer patientId;
    private Integer doctorId;
    private Integer scheduleId;
    private LocalDateTime appointTime;
    private Integer status;//0待就诊 1已完成 2已取消
    private LocalDateTime createTime;
}
