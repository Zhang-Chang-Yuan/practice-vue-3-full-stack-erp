package com.erp.controller;

import com.erp.common.AjaxResult;
import com.erp.common.BaseController;
import com.erp.common.TableDataInfo;
import com.erp.domain.Customer;
import com.erp.service.ICustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 客户管理
 */
@RestController
@RequestMapping("/api/customer")
public class CustomerController extends BaseController {

    @Autowired
    private ICustomerService customerService;

    @GetMapping("/list")
    public TableDataInfo list(Customer customer, HttpServletRequest request) {
        startPage(request);
        return getDataTable(customerService.selectCustomerList(customer));
    }

    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return AjaxResult.success(customerService.selectCustomerById(id));
    }

    @PostMapping
    public AjaxResult add(@RequestBody Customer customer) {
        return AjaxResult.success(customerService.insertCustomer(customer));
    }

    @PutMapping
    public AjaxResult edit(@RequestBody Customer customer) {
        return AjaxResult.success(customerService.updateCustomer(customer));
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id) {
        return AjaxResult.success(customerService.deleteCustomerById(id));
    }
}
