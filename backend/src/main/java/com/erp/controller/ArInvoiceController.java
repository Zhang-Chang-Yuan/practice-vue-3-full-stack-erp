package com.erp.controller;

import com.erp.common.BaseController;
import com.erp.common.TableDataInfo;
import com.erp.domain.ArInvoice;
import com.erp.service.IArInvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * 应收发票（财务域）
 */
@RestController
@RequestMapping("/api/arInvoice")
public class ArInvoiceController extends BaseController {

    @Autowired
    private IArInvoiceService arInvoiceService;

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) String status,
                              @RequestParam(required = false) Boolean overdueOnly,
                              HttpServletRequest request) {
        startPage(request);
        return getDataTable(arInvoiceService.selectInvoiceList(keyword, status, overdueOnly));
    }
}
