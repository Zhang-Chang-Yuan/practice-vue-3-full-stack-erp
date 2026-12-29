package com.erp.service.impl;

import com.erp.common.BusinessException;
import com.erp.domain.Customer;
import com.erp.mapper.CustomerMapper;
import com.erp.service.ICustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class CustomerServiceImpl implements ICustomerService {

    @Autowired
    private CustomerMapper customerMapper;

    @Override
    public List<Customer> selectCustomerList(Customer customer) {
        return customerMapper.selectCustomerList(customer);
    }

    @Override
    public Customer selectCustomerById(Long id) {
        return customerMapper.selectCustomerById(id);
    }

    @Override
    public int insertCustomer(Customer customer) {
        if (customer.getCode() == null || customer.getCode().trim().isEmpty()) {
            throw new BusinessException("客户编码不能为空");
        }
        if (customerMapper.countByCode(customer.getCode(), null) > 0) {
            throw new BusinessException("客户编码已存在：" + customer.getCode());
        }
        if (customer.getStatus() == null) {
            customer.setStatus(1);
        }
        if (customer.getCreateDate() == null) {
            customer.setCreateDate(LocalDate.now());
        }
        return customerMapper.insertCustomer(customer);
    }

    @Override
    public int updateCustomer(Customer customer) {
        if (customer.getId() == null) {
            throw new BusinessException("缺少客户 ID");
        }
        if (customerMapper.countByCode(customer.getCode(), customer.getId()) > 0) {
            throw new BusinessException("客户编码已存在：" + customer.getCode());
        }
        return customerMapper.updateCustomer(customer);
    }

    @Override
    public int deleteCustomerById(Long id) {
        return customerMapper.deleteCustomerById(id);
    }
}
