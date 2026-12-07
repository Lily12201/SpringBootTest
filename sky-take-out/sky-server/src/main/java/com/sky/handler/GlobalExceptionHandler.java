package com.sky.handler;

import com.sky.constant.MessageConstant;
import com.sky.exception.BaseException;
import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLIntegrityConstraintViolationException;

/**
 * 全局异常处理器，处理项目中抛出的业务异常
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 捕获业务异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(SQLIntegrityConstraintViolationException ex){
        log.error("异常信息：{}", ex.getMessage());
        String message = ex.getMessage();
        //Duplicate entry是报错的异常信息
        if(message.contains("Duplicate entry")){
            //异常信息通过空格把它分开，变成一个数组
            String[] split=message.split(" ");
            //"admin"位于数组的下标为2的位置，所以需要把这个位置报错的信息告诉用户，你的id重复了
            //用msgName这个值来接收报错信息
            String msgName=split[2];
            //返回报错信息，调用存放报错信息常量的MessageConstant中
            return Result.error(msgName + MessageConstant.EMPLOYEE_IS_NOTNULL);

        }
        return Result.error(ex.getMessage());

    }
    @ExceptionHandler
    public Result exceptionHandler(RuntimeException ex){
        log.error("异常信息:{}", ex.getMessage());
        //将异常信息返回给前端
        return Result.error(ex.getMessage());
    }

}
