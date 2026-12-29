package com.erp.service;

import java.util.List;
import java.util.Map;

/**
 * 客户服务接口
 */
public interface ICustomerService {

    List<com.erp.domain.Customer> selectCustomerList(com.erp.domain.Customer customer);
    com.erp.domain.Customer selectCustomerById(Long id);
    int insertCustomer(com.erp.domain.Customer customer);
    int updateCustomer(com.erp.domain.Customer customer);
    int deleteCustomerById(Long id);
}
