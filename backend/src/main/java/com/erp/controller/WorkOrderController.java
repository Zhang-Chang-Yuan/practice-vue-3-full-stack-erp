package com.erp.controller;

import com.erp.common.AjaxResult;
import com.erp.common.BaseController;
import com.erp.common.TableDataInfo;
import com.erp.domain.WorkOrder;
import com.erp.service.IWorkOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 生产工单（MES）
 */
@RestController
@RequestMapping("/api/workOrder")
public class WorkOrderController extends BaseController {

    @Autowired
    private IWorkOrderService workOrderService;

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) String status,
                              @RequestParam(required = false) String workshop,
                              HttpServletRequest request) {
        startPage(request);
        return getDataTable(workOrderService.selectWorkOrderList(keyword, status, workshop));
    }

    @PatchMapping("/{id}/progress")
    public AjaxResult report(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        return AjaxResult.success(workOrderService.reportProgress(id, body.get("doneQty")));
    }
}
