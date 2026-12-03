package com.sky.aspect;

import com.sky.annotation.AutoFill;
import com.sky.constant.AutoFillConstant;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 自定义切面类，用于实现公共字段自动填充
 */
@Aspect
@Component
@Slf4j
public class AutoFillAspect {
    /**
     * 切入点：拦截com.sky.mapper包下所有的方法，并且方法上加了@AutoFill注解
     */
    @Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotation.AutoFill)")
    public void autoFillPointCut(){}

    /**
     * 前置通知：在目标方法执行之前，自动填充公共字段
     * @param joinPoint
     */
    @Before("autoFillPointCut()")
    public void autoFill(JoinPoint joinPoint){
        log.info("开始进行公共字段自动填充...");
        //1、获取当前被拦截的方法
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();

        //2、获取方法上的@AutoFill注解
        AutoFill autoFill=signature.getMethod().getAnnotation(AutoFill.class);

        //3、获取注解中操作类型（INSERT/UPDATE)
        OperationType operationType=autoFill.value();

        //4、获取目标方法的参数（就是传进入的实体类对象，Category或Employee）
        Object[] args=joinPoint.getArgs();
        if (args !=null && args.length>0){
            //一般第一个参数就是实体对象
            Object entity=args[0];

            //5、准备要填充的数据
            LocalDateTime now=LocalDateTime.now();
            Long currentId= BaseContext.getCurrentId();

            //6、利用反射给实体类赋值
            try {
                if (operationType.equals(OperationType.INSERT)) {
                    //如果是新增操作，需要填4个字段
                    Method setCreateTime=entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_TIME,LocalDateTime.class);
                    Method setCreateUser=entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_USER,Long.class);
                    Method setUpdateTime=entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME,LocalDateTime.class);
                    Method setUpdateUser=entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER,Long.class);
                   // 执行赋值
                    setCreateTime.invoke(entity,now);
                    setCreateUser.invoke(entity,currentId);
                    setUpdateTime.invoke(entity,now);
                    setUpdateUser.invoke(entity,currentId);
                }else if (operationType.equals(OperationType.UPDATE)) {
                    //如果是修改操作：只需要填2个字段
                    Method setUpdateTime=entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME,LocalDateTime.class);
                    Method setUpdateUser=entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER,Long.class);
                    //执行赋值
                    setUpdateTime.invoke(entity,now);
                    setUpdateUser.invoke(entity,currentId);
                }
            } catch (Exception e) {
                log.error("公共字段自动填充失败：{}", e.getMessage());
            }
        }

    }
}
