package com.erp.service.impl;

import com.erp.domain.ArInvoice;
import com.erp.mapper.ArInvoiceMapper;
import com.erp.service.IArInvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArInvoiceServiceImpl implements IArInvoiceService {

    @Autowired
    private ArInvoiceMapper arInvoiceMapper;

    @Override
    public List<ArInvoice> selectInvoiceList(String keyword, String status, Boolean overdueOnly) {
        return arInvoiceMapper.selectInvoiceList(keyword, status, overdueOnly);
    }
}
