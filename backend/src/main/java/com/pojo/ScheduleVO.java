package com.pojo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ScheduleVO {
    private Integer id;
    private String doctorName;
    private LocalDate workDate;
    private String timeSlot;
    private Integer total;
    private Integer remain;
}
