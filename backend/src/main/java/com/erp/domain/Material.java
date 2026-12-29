package com.erp.domain;

import java.math.BigDecimal;

/**
 * 物料主数据（ERP 基础域）
 */
public class Material {

    /** 主键 */
    private Long id;

    /** 物料编码 */
    private String code;

    /** 物料名称 */
    private String name;

    /** 物料分类 */
    private String category;

    /** 单位 */
    private String unit;

    /** 标准售价（元） */
    private BigDecimal price;

    /** 安全库存 */
    private Integer safetyStock;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getSafetyStock() {
        return safetyStock;
    }

    public void setSafetyStock(Integer safetyStock) {
        this.safetyStock = safetyStock;
    }
}
