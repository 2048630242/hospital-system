package com.conntroller;

import com.mapper.DoctorMapper;
import com.pojo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
    @Autowired
    private DoctorMapper doctorMapper;

    @GetMapping
    public Result list(@RequestParam(required = false) Integer deptId) {
        if (deptId != null) {
            return Result.success(doctorMapper.findByDeptId(deptId));
        }
        return Result.success(doctorMapper.findAll());
    }

    @GetMapping("/{id}")
    public Result detail(@PathVariable Integer id) {
        return Result.success(doctorMapper.getDetail(id));
    }
}
