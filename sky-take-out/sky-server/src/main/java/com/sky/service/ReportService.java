package com.sky.service;

import com.sky.vo.OrderReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;

import java.time.LocalDate;

/**
 * 管理端：数据统计接口
 */
public interface ReportService {
    /**
     * 1、营业额统计
     * @param begin
     * @param end
     * @return
     */
    TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end);

    /**
     * 2、用户统计
     * @param begin
     * @param end
     * @return
     */
    UserReportVO getUserStstistica(LocalDate begin, LocalDate end);

    /**
     * 3、订单统计
     * @param begin
     * @param end
     * @return
     */
    OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end);
}
