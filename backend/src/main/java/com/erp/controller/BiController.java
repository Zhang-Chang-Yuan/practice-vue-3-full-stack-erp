package com.erp.controller;

import com.erp.common.AjaxResult;
import com.erp.service.IBiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * BI 看板聚合接口
 */
@RestController
@RequestMapping("/api/bi")
public class BiController {

    @Autowired
    private IBiService biService;

    @GetMapping("/kpi")
    public AjaxResult kpi() {
        return AjaxResult.success(biService.kpi());
    }

    @GetMapping("/salesTrend")
    public AjaxResult salesTrend(@RequestParam(required = false) Integer months) {
        return AjaxResult.success(biService.salesTrend(months));
    }

    @GetMapping("/topCustomers")
    public AjaxResult topCustomers(@RequestParam(required = false) Integer limit) {
        return AjaxResult.success(biService.topCustomers(limit));
    }

    @GetMapping("/categoryShare")
    public AjaxResult categoryShare() {
        return AjaxResult.success(biService.categoryShare());
    }

    @GetMapping("/workOrderStatus")
    public AjaxResult workOrderStatus() {
        return AjaxResult.success(biService.workOrderStatus());
    }

    @GetMapping("/aging")
    public AjaxResult aging() {
        return AjaxResult.success(biService.aging());
    }
}
