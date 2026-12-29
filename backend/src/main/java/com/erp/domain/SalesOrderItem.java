package com.erp.domain;

import java.math.BigDecimal;

/**
 * 销售订单行（ERP 销售域，行项目）
 */
public class SalesOrderItem {

    /** 主键 */
    private Long id;

    /** 订单 ID */
    private Long orderId;

    /** 物料 ID */
    private Long materialId;

    /** 物料名称（关联字段） */
    private String materialName;

    /** 数量 */
    private BigDecimal qty;

    /** 单价（元） */
    private BigDecimal price;

    /** 行金额（元） */
    private BigDecimal amount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getMaterialId() {
        return materialId;
    }

    public void setMaterialId(Long materialId) {
        this.materialId = materialId;
    }

    public String getMaterialName() {
        return materialName;
    }

    public void setMaterialName(String materialName) {
        this.materialName = materialName;
    }

    public BigDecimal getQty() {
        return qty;
    }

    public void setQty(BigDecimal qty) {
        this.qty = qty;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
