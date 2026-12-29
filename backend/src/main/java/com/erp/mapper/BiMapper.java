package com.erp.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * BI 看板聚合查询 Mapper
 */
public interface BiMapper {

    Map<String, Object> selectKpi(@Param("beginDate") String beginDate);

    List<Map<String, Object>> selectSalesTrend(@Param("months") Integer months);

    List<Map<String, Object>> selectTopCustomers(@Param("limit") Integer limit);

    List<Map<String, Object>> selectCategoryShare();

    List<Map<String, Object>> selectWorkOrderStatus();

    List<Map<String, Object>> selectAging();
}
