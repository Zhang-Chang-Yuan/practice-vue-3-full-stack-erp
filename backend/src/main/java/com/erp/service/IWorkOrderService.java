package com.erp.service;

import java.util.List;
import java.util.Map;

/**
 * 生产工单服务接口
 */
public interface IWorkOrderService {

    List<com.erp.domain.WorkOrder> selectWorkOrderList(String keyword, String status, String workshop);
    int reportProgress(Long id, Integer doneQty);
}
