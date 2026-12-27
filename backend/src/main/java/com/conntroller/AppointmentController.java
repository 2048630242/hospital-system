package com.conntroller;

import com.mapper.AppointmentMapper;
import com.pojo.Result;
import com.service.AppointmentService;
import com.utils.AuthContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private AppointmentMapper appointmentMapper;

    @PostMapping
    public Result create(@RequestBody Map<String, Object> body) {
        if (!"PATIENT".equals(AuthContext.getRole())) {
            return Result.error("仅患者可挂号");
        }
        Object sid = body.get("scheduleId");
        if (sid == null) {
            return Result.error("缺少排班信息");
        }
        appointmentService.book(AuthContext.getUserId(), ((Number) sid).intValue());
        return Result.success("挂号成功");
    }

    @GetMapping("/my")
    public Result my() {
        return Result.success(appointmentMapper.findByPatientId(AuthContext.getUserId()));
    }

    @PostMapping("/{id}/cancel")
    public Result cancel(@PathVariable Integer id) {
        appointmentService.cancel(AuthContext.getUserId(), id);
        return Result.success("取消成功");
    }
}
