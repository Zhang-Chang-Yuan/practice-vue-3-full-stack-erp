package com.erp.domain;

/**
 * 系统用户（登录用，练习简化版）
 */
public class SysUser {

    /** 主键 */
    private Long id;

    /** 登录账号 */
    private String username;

    /** 密码（练习环境明文） */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 角色：admin / sales / finance / planner */
    private String role;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
