package com.conntroller;

import com.mapper.AppointmentMapper;
import com.mapper.DoctorMapper;
import com.mapper.ScheduleMapper;
import com.pojo.Doctor;
import com.pojo.Result;
import com.service.AppointmentService;
import com.utils.AuthContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/doctor")
public class DoctorEndController {
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private ScheduleMapper scheduleMapper;
    @Autowired
    private AppointmentMapper appointmentMapper;
    @Autowired
    private AppointmentService appointmentService;

    private Doctor currentDoctor() {
        if (!"DOCTOR".equals(AuthContext.getRole())) {
            throw new RuntimeException("无权限");
        }
        Doctor doctor = doctorMapper.findByUserId(AuthContext.getUserId());
        if (doctor == null) {
            throw new RuntimeException("当前账号未绑定医生信息");
        }
        return doctor;
    }

    @GetMapping("/schedules")
    public Result schedules() {
        Doctor doctor = currentDoctor();
        return Result.success(scheduleMapper.findByDoctorIdAll(doctor.getId()));
    }

    @GetMapping("/patients")
    public Result patients() {
        Doctor doctor = currentDoctor();
        return Result.success(appointmentMapper.findByDoctorId(doctor.getId()));
    }

    @PostMapping("/appointments/{id}/complete")
    public Result complete(@PathVariable Integer id) {
        Doctor doctor = currentDoctor();
        appointmentService.completeByDoctor(doctor.getId(), id);
        return Result.success("已标记为已就诊");
    }
}
