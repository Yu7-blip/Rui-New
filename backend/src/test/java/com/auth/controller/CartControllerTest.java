// CartControllerTest.java
package com.auth.controller;

import com.auth.dto.CartDTO;
import com.auth.dto.CartItemDTO;
import com.auth.service.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartControllerTest {

    @Mock
    private CartService cartService;

    @InjectMocks
    private CartController cartController;

    private CartDTO mockCart;

    @BeforeEach
    void setUp() {
        // 创建模拟的购物车数据
        mockCart = new CartDTO();
        mockCart.setId(1L);
        mockCart.setUserId(1001L);
        mockCart.setUsername("张三");
        mockCart.setTotalPrice(36.0);
        mockCart.setTotalQuantity(2);

        CartItemDTO item1 = new CartItemDTO();
        item1.setId(1L);
        item1.setProductId(101L);
        item1.setProductName("珍珠奶茶");
        item1.setProductEmoji("🥤");
        item1.setProductPrice(18.0);
        item1.setQuantity(2);

        mockCart.setCartItems(Arrays.asList(item1));
    }

    @Test
    void testGetCart_Success() {
        // 模拟服务层返回
        when(cartService.getCartByUserId(1001L)).thenReturn(mockCart);

        // 执行控制器方法
        ResponseEntity<?> response = cartController.getCart(1001L);

        // 验证结果
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof CartDTO);

        CartDTO result = (CartDTO) response.getBody();
        assertEquals(1001L, result.getUserId());
        assertEquals("张三", result.getUsername());
        assertEquals(36.0, result.getTotalPrice());
        assertEquals(2, result.getTotalQuantity());

        System.out.println("✅ testGetCart_Success 通过");
        System.out.println("   用户ID: " + result.getUserId());
        System.out.println("   用户名: " + result.getUsername());
        System.out.println("   总价: " + result.getTotalPrice());
        System.out.println("   总数量: " + result.getTotalQuantity());
    }

    @Test
    void testAddToCart_Success() {
        // 准备测试数据
        CartDTO updatedCart = new CartDTO();
        updatedCart.setUserId(1001L);
        updatedCart.setTotalPrice(54.0);
        updatedCart.setTotalQuantity(3);

        // 模拟服务层
        when(cartService.addToCart(1001L, 101L, 1)).thenReturn(updatedCart);

        // 执行
        ResponseEntity<?> response = cartController.addToCart(1001L, 101L, 1);

        // 验证
        assertEquals(HttpStatus.OK, response.getStatusCode());
        CartDTO result = (CartDTO) response.getBody();
        assertEquals(54.0, result.getTotalPrice());
        assertEquals(3, result.getTotalQuantity());

        System.out.println("✅ testAddToCart_Success 通过");
        System.out.println("   添加后总价: " + result.getTotalPrice());
        System.out.println("   添加后数量: " + result.getTotalQuantity());
    }

    @Test
    void testAddToCart_ProductNotFound() {
        // 模拟商品不存在的异常
        when(cartService.addToCart(1001L, 999L, 1))
                .thenThrow(new RuntimeException("商品不存在，ID: 999"));

        // 执行
        ResponseEntity<?> response = cartController.addToCart(1001L, 999L, 1);

        // 验证返回400错误
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("商品不存在，ID: 999", response.getBody());

        System.out.println("✅ testAddToCart_ProductNotFound 通过");
        System.out.println("   正确返回错误信息: " + response.getBody());
    }
}