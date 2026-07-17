package com.example.jxc;

import com.example.jxc.entity.*;
import com.example.jxc.mapper.*;
import com.example.jxc.service.InventoryService;
import com.example.jxc.service.PurchaseService;
import com.example.jxc.service.SalesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 进销存系统核心业务模块单元测试
 */
@SpringBootTest
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class JxcApplicationTests {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Autowired
    private InventoryMapper inventoryMapper;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private PurchaseService purchaseService;

    @Autowired
    private SalesService salesService;

    private Product testProduct;
    private Warehouse testWarehouse;

    @BeforeEach
    void setUp() {
        // 创建测试商品
        testProduct = new Product();
        testProduct.setProductCode("TEST001");
        testProduct.setProductName("测试商品");
        testProduct.setProductType("普通商品");
        testProduct.setSpecification("规格A");
        testProduct.setUnit("件");
        testProduct.setPrice(new BigDecimal("100.00"));
        testProduct.setCostPrice(new BigDecimal("80.00"));
        testProduct.setMinStock(10);
        testProduct.setMaxStock(1000);
        testProduct.setBatchRequired(0);
        testProduct.setSerialRequired(0);
        testProduct.setStatus(1);
        productMapper.insert(testProduct);

        // 创建测试仓库
        testWarehouse = new Warehouse();
        testWarehouse.setWarehouseCode("WH001");
        testWarehouse.setWarehouseName("测试仓库");
        testWarehouse.setAddress("测试地址");
        testWarehouse.setManager("管理员");
        testWarehouse.setPhone("13800138000");
        testWarehouse.setStatus(1);
        warehouseMapper.insert(testWarehouse);
    }

    /**
     * 测试库存入库
     */
    @Test
    void testStockIn() {
        // 执行入库
        inventoryService.stockIn(testProduct.getId(), testWarehouse.getId(), null, 100, null, null);

        // 验证库存
        Inventory inventory = inventoryMapper.selectByProductAndWarehouse(testProduct.getId(), testWarehouse.getId());
        assertNotNull(inventory);
        assertEquals(100, inventory.getQuantity());
        assertEquals(0, inventory.getLockedQuantity());
        assertEquals(100, inventory.getAvailableQuantity());
    }

    /**
     * 测试库存出库
     */
    @Test
    void testStockOut() {
        // 先入库
        inventoryService.stockIn(testProduct.getId(), testWarehouse.getId(), null, 100, null, null);

        // 执行出库
        inventoryService.stockOut(testProduct.getId(), testWarehouse.getId(), null, 30, null);

        // 验证库存
        Inventory inventory = inventoryMapper.selectByProductAndWarehouse(testProduct.getId(), testWarehouse.getId());
        assertNotNull(inventory);
        assertEquals(70, inventory.getQuantity());
        assertEquals(0, inventory.getLockedQuantity());
        assertEquals(70, inventory.getAvailableQuantity());
    }

    /**
     * 测试库存不足时出库失败
     */
    @Test
    void testStockOutInsufficient() {
        // 先入库少量库存
        inventoryService.stockIn(testProduct.getId(), testWarehouse.getId(), null, 20, null, null);

        // 尝试出库超过库存数量
        assertThrows(Exception.class, () -> {
            inventoryService.stockOut(testProduct.getId(), testWarehouse.getId(), null, 50, null);
        });
    }

    /**
     * 测试库存锁库功能
     */
    @Test
    void testLockInventory() {
        // 先入库
        inventoryService.stockIn(testProduct.getId(), testWarehouse.getId(), null, 100, null, null);

        // 执行锁库
        List<InventoryService.LockItem> lockItems = new ArrayList<>();
        lockItems.add(new InventoryService.LockItem(testProduct.getId(), testWarehouse.getId(), null, null, 50));
        inventoryService.lockInventory(1L, "sales", lockItems);

        // 验证库存锁定状态
        Inventory inventory = inventoryMapper.selectByProductAndWarehouse(testProduct.getId(), testWarehouse.getId());
        assertNotNull(inventory);
        assertEquals(100, inventory.getQuantity());
        assertEquals(50, inventory.getLockedQuantity());
        assertEquals(50, inventory.getAvailableQuantity());
    }

    /**
     * 测试库存解锁功能
     */
    @Test
    void testUnlockInventory() {
        // 先入库
        inventoryService.stockIn(testProduct.getId(), testWarehouse.getId(), null, 100, null, null);

        // 执行锁库
        List<InventoryService.LockItem> lockItems = new ArrayList<>();
        lockItems.add(new InventoryService.LockItem(testProduct.getId(), testWarehouse.getId(), null, null, 50));
        inventoryService.lockInventory(1L, "sales", lockItems);

        // 执行解锁
        inventoryService.unlockInventory(1L, "sales");

        // 验证库存解锁状态
        Inventory inventory = inventoryMapper.selectByProductAndWarehouse(testProduct.getId(), testWarehouse.getId());
        assertNotNull(inventory);
        assertEquals(100, inventory.getQuantity());
        assertEquals(0, inventory.getLockedQuantity());
        assertEquals(100, inventory.getAvailableQuantity());
    }

    /**
     * 测试采购订单创建和审核流程
     */
    @Test
    void testPurchaseOrderFlow() {
        // 创建采购订单
        PurchaseOrder order = new PurchaseOrder();
        order.setSupplierId(1L);
        order.setSupplierName("测试供应商");
        order.setWarehouseId(testWarehouse.getId());
        order.setWarehouseName(testWarehouse.getWarehouseName());
        order.setExpectedDate(LocalDate.now().plusDays(7));

        List<PurchaseService.PurchaseOrderItemDTO> items = new ArrayList<>();
        items.add(new PurchaseService.PurchaseOrderItemDTO(
                testProduct.getId(),
                testProduct.getProductCode(),
                testProduct.getProductName(),
                testProduct.getSpecification(),
                testProduct.getUnit(),
                50,
                new BigDecimal("90.00"),
                new BigDecimal("4500.00")
        ));

        PurchaseOrder createdOrder = purchaseService.createOrder(order, items);
        assertNotNull(createdOrder);
        assertEquals(0, createdOrder.getStatus());

        // 审核采购订单
        PurchaseOrder approvedOrder = purchaseService.approveOrder(createdOrder.getId());
        assertNotNull(approvedOrder);
        assertEquals(2, approvedOrder.getStatus());
    }

    /**
     * 测试采购入库单创建和审核流程
     */
    @Test
    void testPurchaseInboundFlow() {
        // 创建并审核采购订单
        PurchaseOrder order = new PurchaseOrder();
        order.setSupplierId(1L);
        order.setSupplierName("测试供应商");
        order.setWarehouseId(testWarehouse.getId());
        order.setWarehouseName(testWarehouse.getWarehouseName());
        order.setExpectedDate(LocalDate.now().plusDays(7));

        List<PurchaseService.PurchaseOrderItemDTO> orderItems = new ArrayList<>();
        orderItems.add(new PurchaseService.PurchaseOrderItemDTO(
                testProduct.getId(),
                testProduct.getProductCode(),
                testProduct.getProductName(),
                testProduct.getSpecification(),
                testProduct.getUnit(),
                50,
                new BigDecimal("90.00"),
                new BigDecimal("4500.00")
        ));

        PurchaseOrder approvedOrder = purchaseService.approveOrder(purchaseService.createOrder(order, orderItems).getId());

        // 创建入库单
        List<PurchaseService.InboundItemDTO> inboundItems = new ArrayList<>();
        inboundItems.add(new PurchaseService.InboundItemDTO(
                null,
                testProduct.getId(),
                50,
                new BigDecimal("90.00"),
                null,
                null,
                null
        ));

        PurchaseInbound inbound = purchaseService.createInbound(approvedOrder.getId(), inboundItems);
        assertNotNull(inbound);
        assertEquals(1, inbound.getStatus());

        // 审核入库单（执行入库）
        PurchaseInbound approvedInbound = purchaseService.approveInbound(inbound.getId());
        assertNotNull(approvedInbound);
        assertEquals(2, approvedInbound.getStatus());

        // 验证库存已增加
        Inventory inventory = inventoryMapper.selectByProductAndWarehouse(testProduct.getId(), testWarehouse.getId());
        assertNotNull(inventory);
        assertEquals(50, inventory.getQuantity());
    }

    /**
     * 测试销售订单创建和锁库流程
     */
    @Test
    void testSalesOrderWithLock() {
        // 先入库
        inventoryService.stockIn(testProduct.getId(), testWarehouse.getId(), null, 100, null, null);

        // 创建销售订单
        SalesOrder order = new SalesOrder();
        order.setCustomerId(1L);
        order.setCustomerName("测试客户");
        order.setWarehouseId(testWarehouse.getId());
        order.setWarehouseName(testWarehouse.getWarehouseName());
        order.setExpectedDate(LocalDate.now().plusDays(3));

        List<SalesService.SalesOrderItemDTO> items = new ArrayList<>();
        items.add(new SalesService.SalesOrderItemDTO(
                testProduct.getId(),
                testProduct.getProductCode(),
                testProduct.getProductName(),
                testProduct.getSpecification(),
                testProduct.getUnit(),
                30,
                new BigDecimal("100.00"),
                new BigDecimal("3000.00"),
                null
        ));

        SalesOrder createdOrder = salesService.createOrder(order, items);
        assertNotNull(createdOrder);
        assertEquals(0, createdOrder.getStatus());
        assertEquals(0, createdOrder.getLocked());

        // 审核销售订单（自动锁库）
        SalesOrder approvedOrder = salesService.approveOrder(createdOrder.getId());
        assertNotNull(approvedOrder);
        assertEquals(2, approvedOrder.getStatus());
        assertEquals(1, approvedOrder.getLocked());

        // 验证库存已锁定
        Inventory inventory = inventoryMapper.selectByProductAndWarehouse(testProduct.getId(), testWarehouse.getId());
        assertNotNull(inventory);
        assertEquals(100, inventory.getQuantity());
        assertEquals(30, inventory.getLockedQuantity());
        assertEquals(70, inventory.getAvailableQuantity());
    }

    /**
     * 测试销售订单取消（解锁库存）
     */
    @Test
    void testSalesOrderCancelUnlock() {
        // 先入库
        inventoryService.stockIn(testProduct.getId(), testWarehouse.getId(), null, 100, null, null);

        // 创建并审核销售订单（锁库）
        SalesOrder order = new SalesOrder();
        order.setCustomerId(1L);
        order.setCustomerName("测试客户");
        order.setWarehouseId(testWarehouse.getId());
        order.setWarehouseName(testWarehouse.getWarehouseName());

        List<SalesService.SalesOrderItemDTO> items = new ArrayList<>();
        items.add(new SalesService.SalesOrderItemDTO(
                testProduct.getId(),
                testProduct.getProductCode(),
                testProduct.getProductName(),
                testProduct.getSpecification(),
                testProduct.getUnit(),
                30,
                new BigDecimal("100.00"),
                new BigDecimal("3000.00"),
                null
        ));

        SalesOrder approvedOrder = salesService.approveOrder(salesService.createOrder(order, items).getId());

        // 取消订单（解锁库存）
        SalesOrder cancelledOrder = salesService.cancelOrder(approvedOrder.getId());
        assertNotNull(cancelledOrder);
        assertEquals(5, cancelledOrder.getStatus());
        assertEquals(0, cancelledOrder.getLocked());

        // 验证库存已解锁
        Inventory inventory = inventoryMapper.selectByProductAndWarehouse(testProduct.getId(), testWarehouse.getId());
        assertNotNull(inventory);
        assertEquals(100, inventory.getQuantity());
        assertEquals(0, inventory.getLockedQuantity());
        assertEquals(100, inventory.getAvailableQuantity());
    }

    /**
     * 测试库存不足时销售订单审核失败
     */
    @Test
    void testSalesOrderLockInsufficientStock() {
        // 先入库少量库存
        inventoryService.stockIn(testProduct.getId(), testWarehouse.getId(), null, 20, null, null);

        // 创建销售订单，数量超过库存
        SalesOrder order = new SalesOrder();
        order.setCustomerId(1L);
        order.setCustomerName("测试客户");
        order.setWarehouseId(testWarehouse.getId());

        List<SalesService.SalesOrderItemDTO> items = new ArrayList<>();
        items.add(new SalesService.SalesOrderItemDTO(
                testProduct.getId(),
                testProduct.getProductCode(),
                testProduct.getProductName(),
                testProduct.getSpecification(),
                testProduct.getUnit(),
                50,
                new BigDecimal("100.00"),
                new BigDecimal("5000.00"),
                null
        ));

        SalesOrder createdOrder = salesService.createOrder(order, items);

        // 审核应该失败（库存不足）
        assertThrows(Exception.class, () -> {
            salesService.approveOrder(createdOrder.getId());
        });
    }
}