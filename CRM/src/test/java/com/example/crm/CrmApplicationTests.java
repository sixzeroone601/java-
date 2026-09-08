package com.example.crm;

import com.example.crm.dto.*;
import com.example.crm.response.Result;
import com.example.crm.vo.*;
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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CrmApplicationTests {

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
    void contextLoads() {}

    // ==================== Users CRUD ====================

    @Test
    @Order(2)
    void testCreateUser() {
        UsersDto dto = new UsersDto();
        dto.setUsername("admin");
        dto.setPassword("123456");
        dto.setRealName("管理员");
        dto.setRole("admin");
        dto.setStatus(1);
        ResponseEntity<Result> response = restTemplate.postForEntity(
                baseUrl() + "/api/users", dto, Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(3)
    void testCreateUser2() {
        UsersDto dto = new UsersDto();
        dto.setUsername("sales01");
        dto.setPassword("123456");
        dto.setRealName("张三");
        dto.setRole("sales");
        dto.setStatus(1);
        restTemplate.postForEntity(baseUrl() + "/api/users", dto, Result.class);
    }

    @Test
    @Order(4)
    void testListUsers() {
        ResponseEntity<Result> response = restTemplate.getForEntity(
                baseUrl() + "/api/users", Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(5)
    void testGetUserById() {
        ResponseEntity<Result> response = restTemplate.getForEntity(
                baseUrl() + "/api/users/1", Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(6)
    void testDuplicateUsernameShouldFail() {
        UsersDto dto = new UsersDto();
        dto.setUsername("admin");
        dto.setPassword("123456");
        ResponseEntity<Result> response = restTemplate.postForEntity(
                baseUrl() + "/api/users", dto, Result.class);
        assertEquals(600, response.getBody().getCode());
    }

    // ==================== Customers CRUD ====================

    @Test
    @Order(7)
    void testCreateCustomer() {
        CustomersDto dto = new CustomersDto();
        dto.setName("华为技术有限公司");
        dto.setIndustry("科技");
        dto.setSource("官网");
        dto.setStatus(1);
        dto.setOwnerId(2);
        dto.setAddress("深圳");
        ResponseEntity<Result> response = restTemplate.postForEntity(
                baseUrl() + "/api/customers", dto, Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(8)
    void testCreateCustomer2() {
        CustomersDto dto = new CustomersDto();
        dto.setName("阿里巴巴集团");
        dto.setIndustry("互联网");
        dto.setSource("转介绍");
        dto.setStatus(2);
        dto.setOwnerId(2);
        dto.setAddress("杭州");
        restTemplate.postForEntity(baseUrl() + "/api/customers", dto, Result.class);
    }

    @Test
    @Order(9)
    void testListCustomers() {
        ResponseEntity<Result> response = restTemplate.getForEntity(
                baseUrl() + "/api/customers", Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(10)
    void testGetCustomerById() {
        ResponseEntity<Result> response = restTemplate.getForEntity(
                baseUrl() + "/api/customers/1", Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(11)
    void testUpdateCustomer() {
        CustomersDto dto = new CustomersDto();
        dto.setName("华为技术有限公司");
        dto.setIndustry("通信科技");
        dto.setSource("官网");
        dto.setStatus(2);
        dto.setOwnerId(2);
        dto.setAddress("深圳南山");
        HttpEntity<CustomersDto> entity = new HttpEntity<>(dto, jsonHeaders());
        ResponseEntity<Result> response = restTemplate.exchange(
                baseUrl() + "/api/customers/1", HttpMethod.PUT, entity, Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    // ==================== Contacts CRUD ====================

    @Test
    @Order(12)
    void testCreateContact() {
        ContactsDto dto = new ContactsDto();
        dto.setCustomerId(1);
        dto.setName("李明");
        dto.setPhone("13800138000");
        dto.setEmail("liming@huawei.com");
        dto.setPosition("技术总监");
        dto.setIsPrimary(1);
        ResponseEntity<Result> response = restTemplate.postForEntity(
                baseUrl() + "/api/contacts", dto, Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(13)
    void testListContacts() {
        ResponseEntity<Result> response = restTemplate.getForEntity(
                baseUrl() + "/api/contacts", Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(14)
    void testGetContactsByCustomer() {
        ResponseEntity<Result> response = restTemplate.getForEntity(
                baseUrl() + "/api/contacts?customerId=1", Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    // ==================== FollowUps CRUD ====================

    @Test
    @Order(15)
    void testCreateFollowUp() {
        FollowUpsDto dto = new FollowUpsDto();
        dto.setCustomerId(1);
        dto.setContactId(1);
        dto.setSalesId(2);
        dto.setContent("初次沟通，客户对产品感兴趣");
        dto.setNextFollowDate(LocalDate.now().plusDays(7));
        ResponseEntity<Result> response = restTemplate.postForEntity(
                baseUrl() + "/api/follow-ups", dto, Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(16)
    void testListFollowUps() {
        ResponseEntity<Result> response = restTemplate.getForEntity(
                baseUrl() + "/api/follow-ups", Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(17)
    void testGetFollowUpsByCustomer() {
        ResponseEntity<Result> response = restTemplate.getForEntity(
                baseUrl() + "/api/follow-ups?customerId=1", Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    // ==================== CustomerTags CRUD ====================

    @Test
    @Order(18)
    void testCreateCustomerTag() {
        CustomerTagsDto dto = new CustomerTagsDto();
        dto.setCustomerId(1);
        dto.setTagName("VIP");
        ResponseEntity<Result> response = restTemplate.postForEntity(
                baseUrl() + "/api/customer-tags", dto, Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    @Order(19)
    void testGetTagsByCustomer() {
        ResponseEntity<Result> response = restTemplate.getForEntity(
                baseUrl() + "/api/customer-tags?customerId=1", Result.class);
        assertEquals(200, response.getBody().getCode());
    }

    // ==================== Delete Tests ====================

    @Test
    @Order(20)
    void testDeleteCustomerTag() {
        restTemplate.delete(baseUrl() + "/api/customer-tags/1");
    }

    @Test
    @Order(21)
    void testDeleteFollowUp() {
        restTemplate.delete(baseUrl() + "/api/follow-ups/1");
    }

    @Test
    @Order(22)
    void testDeleteContact() {
        restTemplate.delete(baseUrl() + "/api/contacts/1");
    }

    @Test
    @Order(23)
    void testDeleteCustomer() {
        restTemplate.delete(baseUrl() + "/api/customers/1");
    }

    @Test
    @Order(24)
    void testDeleteUser() {
        restTemplate.delete(baseUrl() + "/api/users/1");
    }
}
