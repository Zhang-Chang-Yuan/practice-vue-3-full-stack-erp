package com.erp.controller;

import com.erp.common.AjaxResult;
import com.erp.common.BaseController;
import com.erp.common.TableDataInfo;
import com.erp.domain.SalesOrder;
import com.erp.service.ISalesOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 销售订单
 */
@RestController
@RequestMapping("/api/salesOrder")
public class SalesOrderController extends BaseController {

    @Autowired
    private ISalesOrderService salesOrderService;

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) String status,
                              @RequestParam(required = false) String beginDate,
                              @RequestParam(required = false) String endDate,
                              HttpServletRequest request) {
        startPage(request);
        return getDataTable(salesOrderService.selectOrderList(keyword, status, beginDate, endDate));
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id) {
        return AjaxResult.success(salesOrderService.selectOrderDetail(id));
    }

    @PostMapping
    public AjaxResult add(@RequestBody SalesOrder order) {
        return AjaxResult.success(salesOrderService.createOrder(order));
    }

    @PatchMapping("/{id}/status")
    public AjaxResult changeStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return AjaxResult.success(salesOrderService.changeStatus(id, body.get("status")));
    }
}
