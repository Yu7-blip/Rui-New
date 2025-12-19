// OrderControllerTest.java - 完全匹配你的代码
package com.auth.controller;

import com.auth.dto.OrderDTO;
import com.auth.dto.OrderItemDTO;
import com.auth.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderController orderController;

    private OrderDTO mockOrder;
    private OrderItemDTO mockOrderItem1;
    private OrderItemDTO mockOrderItem2;

    @BeforeEach
    void setUp() {
        // 创建模拟订单项
        mockOrderItem1 = new OrderItemDTO();
        mockOrderItem1.setId(1L);
        mockOrderItem1.setProductId(101L);
        mockOrderItem1.setProductName("珍珠奶茶");
        mockOrderItem1.setProductEmoji("🥤");
        mockOrderItem1.setQuantity(2);
        mockOrderItem1.setUnitPrice(18.0);

        mockOrderItem2 = new OrderItemDTO();
        mockOrderItem2.setId(2L);
        mockOrderItem2.setProductId(102L);
        mockOrderItem2.setProductName("芒果冰沙");
        mockOrderItem2.setProductEmoji("🥭");
        mockOrderItem2.setQuantity(1);
        mockOrderItem2.setUnitPrice(25.0);

        // 创建模拟订单
        mockOrder = new OrderDTO();
        mockOrder.setId(1L);
        mockOrder.setOrderNumber("ORD202312150001");
        mockOrder.setUserId(1001L);
        mockOrder.setUsername("张三");
        mockOrder.setTotalPrice(61.0); // 18*2 + 25*1
        mockOrder.setStatus("待支付");
        mockOrder.setOrderDate(LocalDateTime.now());
        mockOrder.setCreatedAt(LocalDateTime.now());
        mockOrder.setOrderItems(Arrays.asList(mockOrderItem1, mockOrderItem2));
    }

    @Test
    void testCreateOrder_Success() {
        // Given
        Long userId = 1001L;
        String customerNotes = "不要加糖";

        // 根据你的OrderService方法名：createOrderFromCart
        when(orderService.createOrderFromCart(userId, customerNotes))
                .thenReturn(mockOrder);

        // When
        ResponseEntity<OrderDTO> response = orderController.createOrder(userId, customerNotes);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        OrderDTO result = response.getBody();
        assertEquals("ORD202312150001", result.getOrderNumber());
        assertEquals(1001L, result.getUserId());
        assertEquals("张三", result.getUsername());
        assertEquals(61.0, result.getTotalPrice());
        assertEquals(2, result.getOrderItems().size());

        System.out.println("✅ testCreateOrder_Success 通过");
        System.out.println("   订单号: " + result.getOrderNumber());
        System.out.println("   用户名: " + result.getUsername());
        System.out.println("   总金额: " + result.getTotalPrice());
        System.out.println("   商品数量: " + result.getOrderItems().size());
    }

    @Test
    void testCreateOrder_EmptyCart() {
        // Given
        Long userId = 1001L;

        // 模拟购物车为空的异常
        when(orderService.createOrderFromCart(userId, null))
                .thenThrow(new RuntimeException("购物车为空，无法创建订单"));

        // When
        ResponseEntity<OrderDTO> response = orderController.createOrder(userId, null);

        // Then - 根据你的Controller，返回400错误
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        System.out.println("✅ testCreateOrder_EmptyCart 通过");
        System.out.println("   正确返回400错误");
    }

    @Test
    void testGetUserOrders_Success() {
        // Given
        Long userId = 1001L;
        List<OrderDTO> orders = Arrays.asList(mockOrder);

        // 根据你的OrderService方法名：getUserOrders
        when(orderService.getUserOrders(userId)).thenReturn(orders);

        // When
        ResponseEntity<List<OrderDTO>> response = orderController.getUserOrders(userId);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());

        OrderDTO result = response.getBody().get(0);
        assertEquals("ORD202312150001", result.getOrderNumber());

        System.out.println("✅ testGetUserOrders_Success 通过");
        System.out.println("   成功获取用户订单");
        System.out.println("   订单数量: " + response.getBody().size());
        System.out.println("   第一个订单号: " + result.getOrderNumber());
    }

    @Test
    void testGetOrderById_Success() {
        // Given
        Long orderId = 1L;

        when(orderService.getOrderById(orderId)).thenReturn(mockOrder);

        // When
        ResponseEntity<OrderDTO> response = orderController.getOrderById(orderId);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        System.out.println("✅ testGetOrderById_Success 通过");
        System.out.println("   成功根据ID获取订单");
    }

    @Test
    void testGetOrderById_NotFound() {
        // Given
        Long orderId = 999L;

        when(orderService.getOrderById(orderId)).thenReturn(null);

        // When
        ResponseEntity<OrderDTO> response = orderController.getOrderById(orderId);

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        System.out.println("✅ testGetOrderById_NotFound 通过");
        System.out.println("   正确返回404错误");
    }

    @Test
    void testUpdateOrderStatus_Success() {
        // Given
        Long orderId = 1L;
        String newStatus = "已支付";

        OrderDTO updatedOrder = new OrderDTO();
        updatedOrder.setId(orderId);
        updatedOrder.setOrderNumber("ORD202312150001");
        updatedOrder.setStatus(newStatus);

        // 根据你的OrderService方法名：updateOrderStatus
        when(orderService.updateOrderStatus(orderId, newStatus)).thenReturn(updatedOrder);

        // When
        ResponseEntity<OrderDTO> response = orderController.updateOrderStatus(orderId, newStatus);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(newStatus, response.getBody().getStatus());

        System.out.println("✅ testUpdateOrderStatus_Success 通过");
        System.out.println("   成功更新订单状态为: " + newStatus);
    }

    @Test
    void testCancelOrder_Success() {
        // Given
        Long orderId = 1L;

        OrderDTO cancelledOrder = new OrderDTO();
        cancelledOrder.setId(orderId);
        cancelledOrder.setStatus("cancelled");

        // 根据你的OrderService方法名：cancelOrder
        when(orderService.cancelOrder(orderId)).thenReturn(cancelledOrder);

        // When
        ResponseEntity<OrderDTO> response = orderController.cancelOrder(orderId);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("cancelled", response.getBody().getStatus());

        System.out.println("✅ testCancelOrder_Success 通过");
        System.out.println("   成功取消订单");
    }

    @Test
    void testGetAllOrders_Success() {
        // Given
        List<OrderDTO> orders = Arrays.asList(mockOrder);

        when(orderService.getAllOrders()).thenReturn(orders);

        // When
        ResponseEntity<List<OrderDTO>> response = orderController.getAllOrders();

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());

        System.out.println("✅ testGetAllOrders_Success 通过");
        System.out.println("   成功获取所有订单");
    }

    @Test
    void testGetOrdersByStatus_Success() {
        // Given
        String status = "待支付";
        List<OrderDTO> orders = Arrays.asList(mockOrder);

        when(orderService.getOrdersByStatus(status)).thenReturn(orders);

        // When
        ResponseEntity<List<OrderDTO>> response = orderController.getOrdersByStatus(status);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());

        System.out.println("✅ testGetOrdersByStatus_Success 通过");
        System.out.println("   成功根据状态获取订单: " + status);
    }
}