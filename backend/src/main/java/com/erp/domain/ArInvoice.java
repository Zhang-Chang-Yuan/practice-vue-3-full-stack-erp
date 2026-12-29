package com.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 应收发票（财务域 AR）
 */
public class ArInvoice {

    /** 主键 */
    private Long id;

    /** 发票号 */
    private String invoiceNo;

    /** 客户 ID */
    private Long customerId;

    /** 客户名称（关联字段） */
    private String customerName;

    /** 开票日期 */
    private LocalDate invoiceDate;

    /** 到期日 */
    private LocalDate dueDate;

    /** 应收金额（元） */
    private BigDecimal amount;

    /** 已收金额（元） */
    private BigDecimal receivedAmount;

    /** 收款状态（计算字段：未收款/部分收款/已收清） */
    private String status;

    /** 逾期天数（关联计算字段，未到期为 0） */
    private Integer overdueDays;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getInvoiceNo() {
        return invoiceNo;
    }

    public void setInvoiceNo(String invoiceNo) {
        this.invoiceNo = invoiceNo;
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

    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getReceivedAmount() {
        return receivedAmount;
    }

    public void setReceivedAmount(BigDecimal receivedAmount) {
        this.receivedAmount = receivedAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getOverdueDays() {
        return overdueDays;
    }

    public void setOverdueDays(Integer overdueDays) {
        this.overdueDays = overdueDays;
    }
}
