package com.erp.service;

import java.util.List;
import java.util.Map;

/**
 * BI 看板服务接口
 */
public interface IBiService {

    Map<String, Object> kpi();
    List<Map<String, Object>> salesTrend(Integer months);
    List<Map<String, Object>> topCustomers(Integer limit);
    List<Map<String, Object>> categoryShare();
    List<Map<String, Object>> workOrderStatus();
    List<Map<String, Object>> aging();
}
