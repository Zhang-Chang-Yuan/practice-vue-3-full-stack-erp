package com.erp.service;

import java.util.List;
import java.util.Map;

/**
 * 应收发票服务接口
 */
public interface IArInvoiceService {

    List<com.erp.domain.ArInvoice> selectInvoiceList(String keyword, String status, Boolean overdueOnly);
}
