package com.erp.service;

import java.util.List;
import java.util.Map;

/**
 * 销售订单服务接口
 */
public interface ISalesOrderService {

    List<com.erp.domain.SalesOrder> selectOrderList(String keyword, String status, String beginDate, String endDate);
    Map<String, Object> selectOrderDetail(Long id);
    int createOrder(com.erp.domain.SalesOrder order);
    int changeStatus(Long id, String status);
}
