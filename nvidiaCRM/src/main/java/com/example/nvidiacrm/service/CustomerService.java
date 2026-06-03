package com.example.nvidiacrm.service;

import com.example.nvidiacrm.dao.Customer;
import com.example.nvidiacrm.dao.CustomerRepository;
import com.example.nvidiacrm.dto.CustomerDto;
import com.example.nvidiacrm.vo.CustomerVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class CustomerService {
    @Autowired
    private CustomerRepository customerRepository;

    public CustomerVo getCustomerById(long id) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new RuntimeException("未找到该客户！"));
        CustomerVo customerVo = new CustomerVo();
        BeanUtils.copyProperties(customer, customerVo);
        return customerVo;
    }


    public Customer createCustomer(CustomerDto customerDto) {
        Customer customer = new Customer();
        //判断该客户是否已存在
        boolean exist = customerRepository.existsByCustomerName(customerDto.getCustomerName());
        if (exist) {
            throw new RuntimeException("该客户已存在！");
        }
        BeanUtils.copyProperties(customerDto, customer);
        customer.setCreateTime(new Date());
        return customerRepository.save(customer);
    }

    public void deleteCustomer(long id) {
        customerRepository.findById(id).orElseThrow(() -> new RuntimeException("该客户不存在！"));
        customerRepository.deleteById(id);
    }

    public Customer updateCustomer(long id, CustomerDto customerDto) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new RuntimeException("该客户不存在！"));
        BeanUtils.copyProperties(customerDto, customer);
        return customerRepository.save(customer);
    }

    public List<CustomerVo> getAllCustomers() {
        List<Customer> customers = customerRepository.findAll();
        List<CustomerVo> customerVos = new ArrayList<>();
        for (Customer customer : customers) {
            CustomerVo customerVo = new CustomerVo();
            BeanUtils.copyProperties(customer, customerVo);
            customerVos.add(customerVo);
        }
        return customerVos;
    }
}
