package com.conntroller;

import com.mapper.DepartmentMapper;
import com.pojo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
    @Autowired
    private DepartmentMapper departmentMapper;

    @GetMapping
    public Result list() {
        return Result.success(departmentMapper.findAll());
    }
}
