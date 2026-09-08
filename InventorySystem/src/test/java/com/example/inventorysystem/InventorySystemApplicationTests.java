package com.example.inventorysystem;

import com.example.inventorysystem.dto.PurchaseDto;
import com.example.inventorysystem.dto.SalesDto;
import com.example.inventorysystem.dto.StockDto;
import com.example.inventorysystem.response.Result;
import com.example.inventorysystem.vo.DashboardVo;
import com.example.inventorysystem.vo.PurchaseVo;
import com.example.inventorysystem.vo.SalesVo;
import com.example.inventorysystem.vo.StockVo;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class InventorySystemApplicationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl() {
        return "http://localhost:" + port;
    }

    private HttpHeaders jsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    @Test
    @Order(1)
    void contextLoads() {
    }

    // ==================== Stock CRUD ====================

    @Test
    @Order(2)
    void testCreateStock() {
        StockDto dto = new StockDto();
        dto.setProductName("苹果");
        dto.setStockNum(100);
        ResponseEntity<Result> response = restTemplate.postForEntity(
                baseUrl() + "/api/stocks", dto, Result.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(3)
    void testCreateStock2() {
        StockDto dto = new StockDto();
        dto.setProductName("香蕉");
        dto.setStockNum(40);
        restTemplate.postForEntity(baseUrl() + "/api/stocks", dto, Result.class);
    }

    @Test
    @Order(4)
    void testListStocks() {
        ResponseEntity<Result> response = restTemplate.getForEntity(
                baseUrl() + "/api/stocks", Result.class);
        assertEquals(200, response.getBody().getCode());
        assertNotNull(response.getBody().getData());
    }

    @Test
    @Order(5)
    void testGetStockByName() {
        ResponseEntity<Result> response = restTemplate.getForEntity(
                baseUrl() + "/api/stocks/by-name?productName=苹果", Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(6)
    void testDuplicateStockNameShouldFail() {
        StockDto dto = new StockDto();
        dto.setProductName("苹果");
        dto.setStockNum(10);
        ResponseEntity<Result> response = restTemplate.postForEntity(
                baseUrl() + "/api/stocks", dto, Result.class);
        assertEquals(600, response.getBody().getCode());
    }

    // ==================== Purchase CRUD ====================

    @Test
    @Order(7)
    void testCreatePurchase() {
        PurchaseDto dto = new PurchaseDto();
        dto.setProductName("苹果");
        dto.setPurchaseNum(50);
        dto.setPurchasePrice(new BigDecimal("5.00"));
        dto.setPurchaseDate(LocalDate.now());
        ResponseEntity<Result> response = restTemplate.postForEntity(
                baseUrl() + "/api/purchases", dto, Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(8)
    void testCreatePurchase2() {
        PurchaseDto dto = new PurchaseDto();
        dto.setProductName("香蕉");
        dto.setPurchaseNum(10);
        dto.setPurchasePrice(new BigDecimal("3.00"));
        dto.setPurchaseDate(LocalDate.now());
        restTemplate.postForEntity(baseUrl() + "/api/purchases", dto, Result.class);
    }

    @Test
    @Order(9)
    void testListPurchases() {
        ResponseEntity<Result> response = restTemplate.getForEntity(
                baseUrl() + "/api/purchases", Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(10)
    void testGetPurchaseById() {
        ResponseEntity<Result> response = restTemplate.getForEntity(
                baseUrl() + "/api/purchases/1", Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(11)
    void testUpdatePurchase() {
        PurchaseDto dto = new PurchaseDto();
        dto.setProductName("苹果");
        dto.setPurchaseNum(60);
        dto.setPurchasePrice(new BigDecimal("5.50"));
        dto.setPurchaseDate(LocalDate.now());
        HttpEntity<PurchaseDto> entity = new HttpEntity<>(dto, jsonHeaders());
        ResponseEntity<Result> response = restTemplate.exchange(
                baseUrl() + "/api/purchases/1", HttpMethod.PUT, entity, Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(12)
    void testInvalidPurchaseShouldFail() {
        PurchaseDto dto = new PurchaseDto();
        dto.setProductName("");
        dto.setPurchaseNum(-1);
        dto.setPurchasePrice(new BigDecimal("-1"));
        dto.setPurchaseDate(LocalDate.now());
        ResponseEntity<Result> response = restTemplate.postForEntity(
                baseUrl() + "/api/purchases", dto, Result.class);
        assertNotEquals(200, response.getBody().getCode());
    }

    // ==================== Sales CRUD ====================

    @Test
    @Order(13)
    void testCreateSales() {
        SalesDto dto = new SalesDto();
        dto.setProductName("苹果");
        dto.setSalesNum(20);
        dto.setSalesPrice(new BigDecimal("8.00"));
        dto.setSalesDate(LocalDate.now());
        ResponseEntity<Result> response = restTemplate.postForEntity(
                baseUrl() + "/api/sales", dto, Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(14)
    void testListSales() {
        ResponseEntity<Result> response = restTemplate.getForEntity(
                baseUrl() + "/api/sales", Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(15)
    void testGetSalesById() {
        ResponseEntity<Result> response = restTemplate.getForEntity(
                baseUrl() + "/api/sales/1", Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(16)
    void testInsufficientStockShouldFail() {
        SalesDto dto = new SalesDto();
        dto.setProductName("苹果");
        dto.setSalesNum(99999);
        dto.setSalesPrice(new BigDecimal("8.00"));
        dto.setSalesDate(LocalDate.now());
        ResponseEntity<Result> response = restTemplate.postForEntity(
                baseUrl() + "/api/sales", dto, Result.class);
        assertEquals(600, response.getBody().getCode());
    }

    // ==================== Dashboard ====================

    @Test
    @Order(17)
    void testDashboard() {
        ResponseEntity<Result> response = restTemplate.getForEntity(
                baseUrl() + "/api/dashboard", Result.class);
        assertEquals(200, response.getBody().getCode());
        assertNotNull(response.getBody().getData());
    }

    // ==================== Delete ====================

    @Test
    @Order(18)
    void testDeleteSales() {
        restTemplate.delete(baseUrl() + "/api/sales/1");
    }

    @Test
    @Order(19)
    void testDeletePurchase() {
        restTemplate.delete(baseUrl() + "/api/purchases/1");
    }

    @Test
    @Order(20)
    void testDeleteStock() {
        restTemplate.delete(baseUrl() + "/api/stocks/1");
    }
}
