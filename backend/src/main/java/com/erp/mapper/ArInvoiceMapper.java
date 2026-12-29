package com.erp.mapper;

import com.erp.domain.ArInvoice;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 应收发票 Mapper
 */
public interface ArInvoiceMapper {

    List<com.erp.domain.ArInvoice> selectInvoiceList(@Param("keyword") String keyword, @Param("status") String status, @Param("overdueOnly") Boolean overdueOnly);
}
