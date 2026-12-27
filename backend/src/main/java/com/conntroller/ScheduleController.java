package com.conntroller;

import com.mapper.ScheduleMapper;
import com.pojo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/schedules")
public class ScheduleController {
    @Autowired
    private ScheduleMapper scheduleMapper;

    @GetMapping
    public Result list(@RequestParam Integer doctorId) {
        return Result.success(scheduleMapper.findByDoctorId(doctorId));
    }
}
