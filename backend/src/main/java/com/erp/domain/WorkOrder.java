package com.erp.domain;

import java.time.LocalDate;

/**
 * 生产工单（MES 制造域）
 */
public class WorkOrder {

    /** 主键 */
    private Long id;

    /** 工单号 */
    private String orderNo;

    /** 产出物料 ID */
    private Long materialId;

    /** 产出物料名称（关联字段） */
    private String materialName;

    /** 计划数量 */
    private Integer planQty;

    /** 已完工数量 */
    private Integer doneQty;

    /** 车间 */
    private String workshop;

    /** 状态：待开工/生产中/已完工/已关闭 */
    private String status;

    /** 计划开工日 */
    private LocalDate planStart;

    /** 计划完工日 */
    private LocalDate planEnd;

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

    public Integer getPlanQty() {
        return planQty;
    }

    public void setPlanQty(Integer planQty) {
        this.planQty = planQty;
    }

    public Integer getDoneQty() {
        return doneQty;
    }

    public void setDoneQty(Integer doneQty) {
        this.doneQty = doneQty;
    }

    public String getWorkshop() {
        return workshop;
    }

    public void setWorkshop(String workshop) {
        this.workshop = workshop;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getPlanStart() {
        return planStart;
    }

    public void setPlanStart(LocalDate planStart) {
        this.planStart = planStart;
    }

    public LocalDate getPlanEnd() {
        return planEnd;
    }

    public void setPlanEnd(LocalDate planEnd) {
        this.planEnd = planEnd;
    }
}
