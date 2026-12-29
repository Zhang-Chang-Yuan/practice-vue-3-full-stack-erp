package com.erp.service.impl;

import com.erp.mapper.BiMapper;
import com.erp.service.IBiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class BiServiceImpl implements IBiService {

    @Autowired
    private BiMapper biMapper;

    @Override
    public Map<String, Object> kpi() {
        // 近 12 个月为统计口径
        String beginDate = LocalDate.now().minusMonths(11).withDayOfMonth(1).toString();
        return biMapper.selectKpi(beginDate);
    }

    @Override
    public List<Map<String, Object>> salesTrend(Integer months) {
        int m = (months == null || months < 1) ? 6 : months;
        return biMapper.selectSalesTrend(m);
    }

    @Override
    public List<Map<String, Object>> topCustomers(Integer limit) {
        int l = (limit == null || limit < 1) ? 5 : limit;
        return biMapper.selectTopCustomers(l);
    }

    @Override
    public List<Map<String, Object>> categoryShare() {
        return biMapper.selectCategoryShare();
    }

    @Override
    public List<Map<String, Object>> workOrderStatus() {
        return biMapper.selectWorkOrderStatus();
    }

    @Override
    public List<Map<String, Object>> aging() {
        return biMapper.selectAging();
    }
}
