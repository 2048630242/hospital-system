package com.service;

import com.mapper.AppointmentMapper;
import com.mapper.ScheduleMapper;
import com.pojo.Appointment;
import com.pojo.Schedule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
public class AppointmentService {
    @Autowired
    private ScheduleMapper scheduleMapper;
    @Autowired
    private AppointmentMapper appointmentMapper;

    @Transactional
    public void book(Integer patientId, Integer scheduleId) {
        Schedule schedule = scheduleMapper.findById(scheduleId);
        if (schedule == null) {
            throw new RuntimeException("排班不存在");
        }
        if (schedule.getRemain() == null || schedule.getRemain() <= 0) {
            throw new RuntimeException("该时段号源已满");
        }
        if (appointmentMapper.countActive(patientId, scheduleId) > 0) {
            throw new RuntimeException("您已挂号该时段，请勿重复挂号");
        }
        // 原子扣减，防止并发超卖
        int rows = scheduleMapper.decrementRemain(scheduleId);
        if (rows == 0) {
            throw new RuntimeException("该时段号源已满");
        }
        LocalDate workDate = schedule.getWorkDate();
        LocalTime time = "下午".equals(schedule.getTimeSlot()) ? LocalTime.of(14, 0) : LocalTime.of(9, 0);
        Appointment appointment = new Appointment();
        appointment.setPatientId(patientId);
        appointment.setDoctorId(schedule.getDoctorId());
        appointment.setScheduleId(scheduleId);
        appointment.setAppointTime(LocalDateTime.of(workDate, time));
        appointment.setStatus(0);
        appointmentMapper.insert(appointment);
    }

    @Transactional
    public void cancel(Integer patientId, Integer appointmentId) {
        Appointment appointment = appointmentMapper.findById(appointmentId);
        if (appointment == null) {
            throw new RuntimeException("挂号记录不存在");
        }
        if (!appointment.getPatientId().equals(patientId)) {
            throw new RuntimeException("无权操作该挂号");
        }
        if (appointment.getStatus() != 0) {
            throw new RuntimeException("该挂号无法取消");
        }
        if (appointment.getAppointTime() != null && !appointment.getAppointTime().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("就诊时间已过，无法取消");
        }
        appointmentMapper.updateStatus(appointmentId, 2);
        scheduleMapper.incrementRemain(appointment.getScheduleId());
    }

    @Transactional
    public void completeByDoctor(Integer doctorId, Integer appointmentId) {
        Appointment appointment = appointmentMapper.findById(appointmentId);
        if (appointment == null) {
            throw new RuntimeException("挂号记录不存在");
        }
        if (!appointment.getDoctorId().equals(doctorId)) {
            throw new RuntimeException("无权操作该挂号");
        }
        if (appointment.getStatus() != 0) {
            throw new RuntimeException("该挂号无法标记为已就诊");
        }
        appointmentMapper.updateStatus(appointmentId, 1);
    }
}
