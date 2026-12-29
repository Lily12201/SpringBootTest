package com.sky.service.impl;


import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * 管理端：数据统计服务层
 */
@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    /**
     * 1、营业额统计
     * @param begin
     * @param end
     * @return
     */
    @Override
    public TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end) {

        // 1、存放统计区间内的每一个日期
        List<LocalDate> dateList = new ArrayList<>();
        // 存放每一天对应的营业额
        List<Double> turnoverList = new ArrayList<>();
        // 2、先把开始日期放进去
        dateList.add(begin);

        while (!begin.equals(end)) {
            // 当前日期往后推一天
            begin = begin.plusDays(1);
            // 把新的日期加入集合
            dateList.add(begin);
        }

        // 4、遍历区间内的每一天
        for (LocalDate date : dateList) {
            // 当天开始时间：00:00:00
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            // 当天结束时间：23:59:59
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            // 查询当天已完成订单的营业额总和
            Double turnover = orderMapper.sumTurnover(beginTime, endTime);
            // 如果当天没有营业额，SQL 返回 null，就改成 0.0
            turnover = turnover == null ? 0.0 : turnover;
            // 把当天营业额加入集合
            turnoverList.add(turnover);
        }
        // 5、把日期集合拼成字符串
        // 例如：2026-12-22,2026-12-23,...
        String dateStr = StringUtils.join(dateList, ",");
        // 把营业额集合拼成字符串
        // 例如：0.0,120.5,...
        String turnoverStr = StringUtils.join(turnoverList, ",");

        // 6、使用 Lombok 的 Builder 组装返回对象
        return TurnoverReportVO.builder()
                .dateList(dateStr)
                .turnoverList(turnoverStr)
                .build();

    }

    /**
     * 2、用户统计
     * @param begin
     * @param end
     * @return
     */
    @Override
    public UserReportVO getUserStstistica(LocalDate begin, LocalDate end) {
        //1、存放统计期间的日期、用户总量、新增用户
        List<LocalDate> dateList = new ArrayList<>();
        List<Integer> newUserList = new ArrayList<>();
        List<Integer>totalUserList = new ArrayList<>();
        //2、放入开始日期
        dateList.add(begin);
        // 3、一直循环，直到 begin 变成 end
        while (!begin.equals(end)) {
            begin = begin.plusDays(1);
            dateList.add(begin);
        }
        //4、遍历循环区间的每天的新增用户+累加用户
        for (LocalDate date : dateList) {
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            //查询当天新用户
           Integer newUser=userMapper.countNewUser(beginTime,endTime);
           //查询总用户
            Integer totalUser=userMapper.countTotalUser(endTime);
            //把查询的新用户和累计用户加入集合
            newUserList.add(newUser);
            totalUserList.add(totalUser);
        }
        //5、把日期、用户总量、新增用户都拼接成字符串
        String dateStr = StringUtils.join(dateList, ",");
        String newUserStr= StringUtils.join(newUserList, ",");
        String  totalUserStr= StringUtils.join(totalUserList, ",");
        //6、返回查询的数据
        return UserReportVO.builder()
                .dateList(dateStr)
                .newUserList(newUserStr)
                .totalUserList(totalUserStr)
                .build();
    }
}
