package com.erp.service.impl;

import com.erp.common.BusinessException;
import com.erp.domain.WorkOrder;
import com.erp.mapper.WorkOrderMapper;
import com.erp.service.IWorkOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkOrderServiceImpl implements IWorkOrderService {

    @Autowired
    private WorkOrderMapper workOrderMapper;

    @Override
    public List<WorkOrder> selectWorkOrderList(String keyword, String status, String workshop) {
        return workOrderMapper.selectWorkOrderList(keyword, status, workshop);
    }

    @Override
    public int reportProgress(Long id, Integer doneQty) {
        if (doneQty == null || doneQty < 0) {
            throw new BusinessException("完工数量必须为非负整数");
        }
        WorkOrder order = workOrderMapper.selectWorkOrderById(id);
        if (order == null) {
            throw new BusinessException("工单不存在：" + id);
        }
        if (doneQty > order.getPlanQty()) {
            throw new BusinessException("完工数量不能大于计划数量 " + order.getPlanQty());
        }
        return workOrderMapper.reportProgress(id, doneQty);
    }
}
