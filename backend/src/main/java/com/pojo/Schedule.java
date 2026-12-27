package com.pojo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class Schedule {
    private Integer id;
    private Integer doctorId;
    private LocalDate workDate;
    private String timeSlot;//上午 / 下午
    private Integer total;
    private Integer remain;
}
