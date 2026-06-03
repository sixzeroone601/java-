package com.example.nvidiacrm.controller;

import com.example.nvidiacrm.dao.Customer;
import com.example.nvidiacrm.dto.CustomerDto;
import com.example.nvidiacrm.response.Response;
import com.example.nvidiacrm.service.CustomerService;
import com.example.nvidiacrm.vo.CustomerVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "客户管理")
@RestController
public class CustomerController {
    @Autowired
    private CustomerService customerService;

    @Operation(summary = "根据ID获取客户")
    @GetMapping("/customer/{id}")
    public Response<CustomerVo> getCustomerById(@PathVariable long id) {
        CustomerVo customerVo = customerService.getCustomerById(id);
        return Response.success(customerVo);
    }

    @Operation(summary = "获取所有客户")
    @GetMapping("/customers")
    public Response<List<CustomerVo>> getAllCustomers() {
        List<CustomerVo> customerVos = customerService.getAllCustomers();
        return Response.success(customerVos);
    }

    @Operation(summary = "创建客户")
    @PostMapping("/customer")
    public Response<Customer> createCustomer(@RequestBody @Valid CustomerDto customerDto){
        Customer customer = customerService.createCustomer(customerDto);
        return Response.success(customer);
    }

    @Operation(summary = "删除客户")
    @DeleteMapping("/customer/{id}")
    public Response<String> deleteCustomer(@PathVariable long id) {
        customerService.deleteCustomer(id);
        return Response.success("删除成功！");
    }

    @Operation(summary = "修改客户")
    @PutMapping("/customer/{id}")
    public Response<Customer> updateCustomer(@PathVariable long id, @RequestBody @Valid CustomerDto customerDto) {
        Customer customer = customerService.updateCustomer(id, customerDto);
        return Response.success(customer);
    }
}
