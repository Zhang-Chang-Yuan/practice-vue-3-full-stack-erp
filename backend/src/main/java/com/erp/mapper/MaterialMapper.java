package com.erp.mapper;

import com.erp.domain.Material;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 物料 Mapper
 */
public interface MaterialMapper {

    List<Material> selectMaterialList(Material material);
}
