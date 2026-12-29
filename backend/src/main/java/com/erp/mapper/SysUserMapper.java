package com.erp.mapper;

import com.erp.domain.SysUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 用户 Mapper
 */
public interface SysUserMapper {

    com.erp.domain.SysUser selectByUsername(@Param("username") String username);
}
