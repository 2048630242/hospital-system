package com.exception;

import com.pojo.Result;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GloabExceptionHannder {
    @ExceptionHandler
    public Result handleException(Exception e){
        e.printStackTrace();
        return Result.error(StringUtils.hasLength(e.getMessage()) ? e.getMessage() : "服务器错误");
    }

    // 并发场景下仍可能触发数据库唯一索引，转为友好提示
    @ExceptionHandler(DuplicateKeyException.class)
    public Result handleDuplicateKey(DuplicateKeyException e) {
        String msg = e.getMessage();
        if (msg != null && msg.contains("uk_patient_schedule_active")) {
            return Result.error("您已挂号该时段，请勿重复挂号");
        }
        if (msg != null && msg.contains("uk_username")) {
            return Result.error("用户名已存在");
        }
        return Result.error("数据已存在，请勿重复操作");
    }
}
