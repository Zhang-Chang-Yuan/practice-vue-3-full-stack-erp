package com.erp.mapper;

import com.erp.domain.WorkOrder;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 生产工单 Mapper
 */
public interface WorkOrderMapper {

    List<WorkOrder> selectWorkOrderList(@Param("keyword") String keyword, @Param("status") String status, @Param("workshop") String workshop);
    WorkOrder selectWorkOrderById(Long id);
    int reportProgress(@Param("id") Long id, @Param("doneQty") Integer doneQty);
}
