package com.sky.service.impl;


import com.sky.dto.GoodsSalesDTO;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkspaceService;
import com.sky.vo.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.sun.deploy.trace.Trace.flush;

/**
 * 管理端：数据统计服务层
 */
@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private WorkspaceService workspaceService;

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

    /**
     * 3、订单统计
     * @param begin
     * @param end
     * @return
     */
    @Override
    public OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end) {
        //1、创建集合存放期间订单日期、每日订单数、每日有效订单数
        List<LocalDate> dateList = new ArrayList<>();
        List<Integer>orderCountList = new ArrayList<>();
        List<Integer>validOrderCountList = new ArrayList<>();
        //2、先把开始日期放进集合（循环里是从 begin+1 开始加的，所以这里必须手动加第一次）
        dateList.add(begin);
        //3、循环递增，直到 begin 追平 end，这样 dateList 就是 [begin, end] 闭区间且顺序递增
        while (!begin.equals(end)) {
            begin = begin.plusDays(1);
            dateList.add(begin);
        }
        //4、遍历每一天，分别统计当天的订单总数和有效订单数
        for (LocalDate date : dateList) {
            // 取当天 00:00:00.000 和 23:59:59.999，把这一天完整包住
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            //当天订单总数
            Integer orderCount=orderMapper.countOrder(beginTime,endTime);
            //当天有效订单数
            Integer validOrderCount=orderMapper.countValidOrder(beginTime,endTime);
            //把查询的全部订单和有效订单放入集合中
            orderCountList.add(orderCount);
            validOrderCountList.add(validOrderCount);
        }
        //6、再按整个区间做一次汇总统计（首日 00:00 ~ 末日 23:59）
        LocalDateTime beginTime = LocalDateTime.of(dateList.get(0), LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(dateList.get(dateList.size()-1), LocalTime.MAX);
        //区间订单总数
        Integer totalOrderCount=orderMapper.countOrder(beginTime,endTime);
        //区间有效订单总数
        Integer validOrderCount=orderMapper.countValidOrder(beginTime,endTime);

        //7、计算订单完成率 = 有效订单 / 订单总数，分母为 0 时直接给 0.0，避免除零
        Double orderCompletionRate=0.0;
        if(totalOrderCount !=0){
            orderCompletionRate=validOrderCount*1.0/totalOrderCount;
        }
        //8、三个集合都转成逗号分隔的字符串
        String dateStr = StringUtils.join(dateList, ",");
        String orderCountStr = StringUtils.join(orderCountList, ",");
        String validOrderCountStr=StringUtils.join(validOrderCountList, ",");
        //9、组装 VO 返回
        return OrderReportVO.builder()
                .dateList(dateStr)
                .orderCountList(orderCountStr)
                .validOrderCountList(validOrderCountStr)
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();
    }

    /**
     * 4、查询销量排名top10接口
     * 统计区间内销量最高的前 10 个菜品，返回「名称串」和「销量串」供前端画横向柱状图
     * @param begin
     * @param end
     * @return
     */
    @Override
    public SalesTop10ReportVO getSalesTop10(LocalDate begin, LocalDate end) {
        //1、把日期补成完整的一天：begin 取当天 00:00:00.000，end 取当天 23:59:59.999
        LocalDateTime beginTime = LocalDateTime.of(begin, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(end, LocalTime.MAX);

        //2、一次性查出 TOP10 结果集
        //   返回的 GoodsSalesDTO 里只有两个字段：name（菜品名）、number（销量合计）
        List<GoodsSalesDTO> salesTop10 = orderMapper.getSalesTop10(beginTime, endTime);
        //3、从结果集中拆出菜品名称集合，顺序与销量集合严格一一对应
        List<String> nameList = salesTop10.stream()
                .map(GoodsSalesDTO::getName)
                .collect(Collectors.toList());
        //4、从结果集中拆出销量集合（Integer），同样保持 SQL 给出的排序
        List<Integer> numberList = salesTop10.stream()
                .map(GoodsSalesDTO::getNumber)
                .collect(Collectors.toList());

        //5、两个集合同步转成逗号分隔的字符串，和前面两个统计接口的处理方式保持一致
        //   VO 里定义的是 String，前端拿到后 split(',') 再转数组画图
        String nameStr = StringUtils.join(nameList, ",");
        String numberStr = StringUtils.join(numberList, ",");

        //6、组装 VO 返回
        return SalesTop10ReportVO.builder()
                .nameList(nameStr)
                .numberList(numberStr)
                .build();

    }

    /**
     * 5、导出Excel报表接口
     * @param response
     */
    @Override
    public void exportBussinessData(HttpServletResponse response) {
        //1、统计区间：近30天，今天不算
        LocalDate begin = LocalDate.now().minusDays(30);
        LocalDate end = LocalDate.now().minusDays(1);

        //2、概览数据（仍复用工作台方法）
        BusinessDataVO overview = workspaceService.getBusinessData(
                LocalDateTime.of(begin, LocalTime.MIN),
                LocalDateTime.of(end, LocalTime.MAX));

        //3、创建一个空工作簿
        try (XSSFWorkbook excel = new XSSFWorkbook()) {
            Sheet sheet = excel.createSheet("运营数据报表");

            //表头加粗样式
            CellStyle headerStyle = excel.createCellStyle();
            Font headerFont = excel.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            //第1行：标题
            Row row0 = sheet.createRow(0);
            row0.createCell(0).setCellValue("运营数据报表");

            //第2行：时间区间
            Row row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue("时间：" + begin + " 至 " + end);

            //第4行：概览（营业额 / 订单完成率 / 新增用户数）
            Row row3 = sheet.createRow(3);
            row3.createCell(0).setCellValue("营业额");
            row3.createCell(1).setCellValue(overview.getTurnover());
            row3.createCell(2).setCellValue("订单完成率");
            row3.createCell(3).setCellValue(overview.getOrderCompletionRate());
            row3.createCell(4).setCellValue("新增用户数");
            row3.createCell(5).setCellValue(overview.getNewUsers());

            //第5行：概览（有效订单数 / 平均客单价）
            Row row4 = sheet.createRow(4);
            row4.createCell(0).setCellValue("有效订单数");
            row4.createCell(1).setCellValue(overview.getValidOrderCount());
            row4.createCell(2).setCellValue("平均客单价");
            row4.createCell(3).setCellValue(overview.getUnitPrice());

            //第7行：明细表头
            Row header = sheet.createRow(6);
            String[] titles = {"日期", "营业额", "订单完成率", "新增用户数", "有效订单数", "平均客单价"};
            for (int c = 0; c < titles.length; c++) {
                Cell cell = header.createCell(c);
                cell.setCellValue(titles[c]);
                cell.setCellStyle(headerStyle);
            }

            //第8~37行：30天明细
            for (int i = 0; i < 30; i++) {
                LocalDate date = begin.plusDays(i);
                BusinessDataVO dayData = workspaceService.getBusinessData(
                        LocalDateTime.of(date, LocalTime.MIN),
                        LocalDateTime.of(date, LocalTime.MAX));

                Row r = sheet.createRow(7 + i);
                r.createCell(0).setCellValue(date.toString());
                r.createCell(1).setCellValue(dayData.getTurnover());
                r.createCell(2).setCellValue(dayData.getOrderCompletionRate());
                r.createCell(3).setCellValue(dayData.getNewUsers());
                r.createCell(4).setCellValue(dayData.getValidOrderCount());
                r.createCell(5).setCellValue(dayData.getUnitPrice());
            }

            //自动适应列宽
            for (int c = 0; c < titles.length; c++) {
                sheet.autoSizeColumn(c);
            }

            //4、设置下载响应头，再写出 Excel 二进制流
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("运营数据报表.xlsx", "UTF-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName);

            ServletOutputStream out = response.getOutputStream();
            excel.write(out);
            out.flush();
        } catch (Exception e) {
            throw new RuntimeException("导出运营数据报表失败", e);
        }

    }
}
