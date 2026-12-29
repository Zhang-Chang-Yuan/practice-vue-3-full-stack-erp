package com.erp.mapper;

import com.erp.domain.SalesOrder;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 销售订单 Mapper
 */
public interface SalesOrderMapper {

    List<SalesOrder> selectOrderList(@Param("keyword") String keyword, @Param("status") String status, @Param("beginDate") String beginDate, @Param("endDate") String endDate);
    SalesOrder selectOrderById(Long id);
    List<com.erp.domain.SalesOrderItem> selectItemsByOrderId(Long orderId);
    int insertOrder(SalesOrder order);
    int updateStatus(@Param("id") Long id, @Param("status") String status);
}
