package com.pojo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AppointmentVO {
    private Integer id;
    private String doctorName;
    private String deptName;
    private String patientName;
    private String phone;
    private LocalDateTime appointTime;
    private Integer status;
}
