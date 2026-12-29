package com.erp.controller;

import com.erp.common.AjaxResult;
import com.erp.domain.SysUser;
import com.erp.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 登录（练习环境：返回随机 token，不做真实鉴权）
 */
@RestController
@RequestMapping("/api")
public class LoginController {

    @Autowired
    private SysUserMapper sysUserMapper;

    @PostMapping("/login")
    public AjaxResult login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null || !user.getPassword().equals(password)) {
            return AjaxResult.error(401, "账号或密码错误");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("token", UUID.randomUUID().toString().replace("-", ""));
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("role", user.getRole());
        return AjaxResult.success(data);
    }
}
