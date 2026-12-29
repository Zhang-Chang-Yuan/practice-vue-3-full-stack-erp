package com.erp.controller;

import com.erp.common.AjaxResult;
import com.erp.domain.Material;
import com.erp.service.IMaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 物料（下拉选项 + 列表）
 */
@RestController
@RequestMapping("/api/material")
public class MaterialController {

    @Autowired
    private IMaterialService materialService;

    @GetMapping("/list")
    public AjaxResult list(Material material) {
        return AjaxResult.success(materialService.selectMaterialList(material));
    }
}
