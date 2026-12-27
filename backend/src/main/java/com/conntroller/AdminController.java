package com.conntroller;

import com.mapper.AppointmentMapper;
import com.mapper.DepartmentMapper;
import com.mapper.DoctorMapper;
import com.mapper.NoticeMapper;
import com.mapper.ScheduleMapper;
import com.pojo.Department;
import com.pojo.Doctor;
import com.pojo.Notice;
import com.pojo.Result;
import com.pojo.Schedule;
import com.pojo.User;
import com.service.UserService;
import com.utils.AuthContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    @Autowired
    private DepartmentMapper departmentMapper;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private ScheduleMapper scheduleMapper;
    @Autowired
    private NoticeMapper noticeMapper;
    @Autowired
    private AppointmentMapper appointmentMapper;
    @Autowired
    private UserService userService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    private void checkAdmin() {
        if (!"ADMIN".equals(AuthContext.getRole())) {
            throw new RuntimeException("无权限");
        }
    }

    // ===== 科室管理 =====
    @GetMapping("/departments")
    public Result listDepartments() {
        checkAdmin();
        return Result.success(departmentMapper.findAll());
    }

    @PostMapping("/departments")
    public Result createDepartment(@RequestBody Department department) {
        checkAdmin();
        departmentMapper.insert(department);
        return Result.success("创建成功");
    }

    @PutMapping("/departments/{id}")
    public Result updateDepartment(@PathVariable Integer id, @RequestBody Department department) {
        checkAdmin();
        department.setId(id);
        departmentMapper.update(department);
        return Result.success("更新成功");
    }

    @DeleteMapping("/departments/{id}")
    public Result deleteDepartment(@PathVariable Integer id) {
        checkAdmin();
        departmentMapper.delete(id);
        return Result.success("删除成功");
    }

    // ===== 医生管理 =====
    @GetMapping("/doctors")
    public Result listDoctors() {
        checkAdmin();
        return Result.success(doctorMapper.findAll());
    }

    @PostMapping("/doctors")
    public Result createDoctor(@RequestBody Map<String, Object> body) {
        checkAdmin();
        String name = (String) body.get("name");
        Object deptIdObj = body.get("deptId");
        if (name == null || deptIdObj == null) {
            return Result.error("姓名和科室不能为空");
        }
        // 医生姓名存在 user 表，先建 user 再建 doctor 关联
        User user = new User();
        user.setUsername("doc" + System.currentTimeMillis());
        user.setPassword(passwordEncoder.encode("123456"));
        user.setName(name);
        user.setRole("DOCTOR");
        userService.insert(user);

        Doctor doctor = new Doctor();
        doctor.setUserId(user.getId());
        doctor.setDeptId(((Number) deptIdObj).intValue());
        doctor.setTitle((String) body.get("title"));
        doctor.setIntroduction((String) body.get("introduction"));
        doctorMapper.insert(doctor);
        return Result.success("创建成功");
    }

    @PutMapping("/doctors/{id}")
    public Result updateDoctor(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        checkAdmin();
        Doctor doctor = doctorMapper.findById(id);
        if (doctor == null) {
            return Result.error("医生不存在");
        }
        if (body.get("name") != null) {
            userService.updateName(doctor.getUserId(), (String) body.get("name"));
        }
        if (body.get("deptId") != null) {
            doctor.setDeptId(((Number) body.get("deptId")).intValue());
        }
        doctor.setTitle((String) body.get("title"));
        doctor.setIntroduction((String) body.get("introduction"));
        doctorMapper.update(doctor);
        return Result.success("更新成功");
    }

    @DeleteMapping("/doctors/{id}")
    public Result deleteDoctor(@PathVariable Integer id) {
        checkAdmin();
        Doctor doctor = doctorMapper.findById(id);
        if (doctor != null) {
            doctorMapper.delete(id);
            userService.delete(doctor.getUserId());
        }
        return Result.success("删除成功");
    }

    // ===== 排班管理 =====
    @GetMapping("/schedules")
    public Result listSchedules() {
        checkAdmin();
        return Result.success(scheduleMapper.findAllWithDoctor());
    }

    @PostMapping("/schedules")
    public Result createSchedule(@RequestBody Schedule schedule) {
        checkAdmin();
        scheduleMapper.insert(schedule);
        return Result.success("创建成功");
    }

    @PutMapping("/schedules/{id}")
    public Result updateSchedule(@PathVariable Integer id, @RequestBody Schedule schedule) {
        checkAdmin();
        Schedule existing = scheduleMapper.findById(id);
        if (existing == null) {
            return Result.error("排班不存在");
        }
        Integer total = schedule.getTotal();
        if (total == null || total < 0) {
            return Result.error("总号数不能为空且不能为负数");
        }
        int occupied = appointmentMapper.countOccupiedBySchedule(id);
        if (total < occupied) {
            return Result.error("总号数不能小于已挂号数（当前已挂 " + occupied + " 个）");
        }
        scheduleMapper.updateTotal(id, total);
        return Result.success("更新成功");
    }

    @DeleteMapping("/schedules/{id}")
    public Result deleteSchedule(@PathVariable Integer id) {
        checkAdmin();
        if (appointmentMapper.countOccupiedBySchedule(id) > 0) {
            return Result.error("该排班已有患者挂号，无法删除");
        }
        scheduleMapper.delete(id);
        return Result.success("删除成功");
    }

    // ===== 公告管理 =====
    @GetMapping("/notices")
    public Result listNotices() {
        checkAdmin();
        return Result.success(noticeMapper.findAll());
    }

    @PostMapping("/notices")
    public Result createNotice(@RequestBody Notice notice) {
        checkAdmin();
        noticeMapper.insert(notice);
        return Result.success("发布成功");
    }

    @DeleteMapping("/notices/{id}")
    public Result deleteNotice(@PathVariable Integer id) {
        checkAdmin();
        noticeMapper.delete(id);
        return Result.success("删除成功");
    }
}