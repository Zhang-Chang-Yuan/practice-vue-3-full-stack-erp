package com.erp.mapper;

import com.erp.domain.Customer;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 客户 Mapper
 */
public interface CustomerMapper {

    List<Customer> selectCustomerList(Customer customer);
    Customer selectCustomerById(Long id);
    int insertCustomer(Customer customer);
    int updateCustomer(Customer customer);
    int deleteCustomerById(Long id);
    int countByCode(@Param("code") String code, @Param("excludeId") Long excludeId);
}
