package com.erp.common;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 控制器基类：提供 startPage() / getDataTable()，与若依用法一致
 */
public class BaseController {

    protected void startPage(HttpServletRequest request) {
        int pageNum = parseInt(request.getParameter("pageNum"), 1);
        int pageSize = parseInt(request.getParameter("pageSize"), 10);
        if (pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize < 1 || pageSize > 200) {
            pageSize = 10;
        }
        PageHelper.startPage(pageNum, pageSize);
    }

    protected TableDataInfo getDataTable(List<?> list) {
        TableDataInfo rspData = new TableDataInfo();
        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }

    private int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }
}
