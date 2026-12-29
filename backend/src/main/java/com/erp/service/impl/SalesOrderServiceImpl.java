package com.erp.service.impl;

import com.erp.common.BusinessException;
import com.erp.domain.SalesOrder;
import com.erp.mapper.SalesOrderMapper;
import com.erp.service.ISalesOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SalesOrderServiceImpl implements ISalesOrderService {

    @Autowired
    private SalesOrderMapper salesOrderMapper;

    @Override
    public List<SalesOrder> selectOrderList(String keyword, String status, String beginDate, String endDate) {
        return salesOrderMapper.selectOrderList(keyword, status, beginDate, endDate);
    }

    @Override
    public Map<String, Object> selectOrderDetail(Long id) {
        SalesOrder order = salesOrderMapper.selectOrderById(id);
        if (order == null) {
            throw new BusinessException("订单不存在：" + id);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("items", salesOrderMapper.selectItemsByOrderId(id));
        return result;
    }

    @Override
    public int createOrder(SalesOrder order) {
        if (order.getOrderNo() == null || order.getOrderNo().trim().isEmpty()) {
            String no = "SO" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                    + String.format("%03d", (int) (Math.random() * 1000));
            order.setOrderNo(no);
        }
        if (order.getOrderDate() == null) {
            order.setOrderDate(LocalDate.now());
        }
        if (order.getStatus() == null) {
            order.setStatus("待审核");
        }
        if (order.getCurrency() == null) {
            order.setCurrency("CNY");
        }
        return salesOrderMapper.insertOrder(order);
    }

    @Override
    public int changeStatus(Long id, String status) {
        List<String> allowed = java.util.Arrays.asList("待审核", "已审核", "部分发货", "已完成", "已取消");
        if (!allowed.contains(status)) {
            throw new BusinessException("非法订单状态：" + status);
        }
        return salesOrderMapper.updateStatus(id, status);
    }
}
