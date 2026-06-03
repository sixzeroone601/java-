package com.example.inventorymanagement.service;

import com.example.inventorymanagement.dao.Sales;
import com.example.inventorymanagement.dao.SalesRepository;
import com.example.inventorymanagement.dto.SalesDto;
import com.example.inventorymanagement.vo.SalesVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class SalesServiceImpl implements SalesService {
    @Autowired
    private SalesRepository salesRepository;

    @Override
    public SalesVo addSales(SalesDto salesDto) {
        Sales sales = new Sales();
        BeanUtils.copyProperties(salesDto, sales);
        sales.setSalesDate(new Date());
        SalesVo salesVo = new SalesVo();
        BeanUtils.copyProperties(sales, salesVo);
        salesRepository.save(sales);
        return salesVo;
    }

    @Override
    public void deleteSales(Long id) {
        Sales sales = salesRepository.findById(id).orElseThrow(() -> new RuntimeException("销售信息不存在！"));
        salesRepository.delete(sales);
    }

    @Override
    public SalesVo updateSales(Long id, SalesDto salesDto) {
        Sales sales = salesRepository.findById(id).orElseThrow(() -> new RuntimeException("销售信息不存在！"));
        sales.setProductName(salesDto.getProductName());
        sales.setSalesNum(salesDto.getSalesNum());
        sales.setSalesPrice(salesDto.getSalesPrice());
        salesRepository.save(sales);
        SalesVo salesVo = new SalesVo();
        BeanUtils.copyProperties(sales, salesVo);
        return salesVo;
    }

    @Override
    public SalesVo getSales(Long id) {
        Sales sales = salesRepository.findById(id).orElseThrow(() -> new RuntimeException("销售信息不存在！"));
        SalesVo salesVo = new SalesVo();
        BeanUtils.copyProperties(sales, salesVo);
        return salesVo;
    }

    @Override
    public List<SalesVo> getAllSales() {
        List<Sales> sales = salesRepository.findAll();
        List<SalesVo> salesVos = new ArrayList<>();
        for (Sales sale : sales) {
            SalesVo salesVo = new SalesVo();
            BeanUtils.copyProperties(sale, salesVo);
            salesVos.add(salesVo);
        }
        return salesVos;
    }
}