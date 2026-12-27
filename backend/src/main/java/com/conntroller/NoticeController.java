package com.conntroller;

import com.mapper.NoticeMapper;
import com.pojo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notices")
public class NoticeController {
    @Autowired
    private NoticeMapper noticeMapper;

    @GetMapping
    public Result list() {
        return Result.success(noticeMapper.findAll());
    }
}
