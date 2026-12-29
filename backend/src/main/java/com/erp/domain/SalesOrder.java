package com.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 销售订单（ERP 销售域，抬头）
 */
public class SalesOrder {

    /** 主键 */
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 客户 ID */
    private Long customerId;

    /** 客户名称（关联字段，非表列） */
    private String customerName;

    /** 下单日期 */
    private LocalDate orderDate;

    /** 状态：待审核/已审核/部分发货/已完成/已取消 */
    private String status;

    /** 币种 */
    private String currency;

    /** 订单金额（元） */
    private BigDecimal totalAmount;

    /** 业务员 */
    private String salesman;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getSalesman() {
        return salesman;
    }

    public void setSalesman(String salesman) {
        this.salesman = salesman;
    }
}
