package com.erp.service;

import java.util.List;
import java.util.Map;

/**
 * 物料服务接口
 */
public interface IMaterialService {

    List<com.erp.domain.Material> selectMaterialList(com.erp.domain.Material material);
}
