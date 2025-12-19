// CartIntegrationTest.java
package com.auth.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CartIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testCartAPI_Integration() {
        System.out.println("=== 开始集成测试 ===");

        // 测试1：获取不存在的用户的购物车（应该返回错误）
        ResponseEntity<String> response1 = restTemplate.getForEntity(
                "/api/cart/999999",
                String.class
        );

        System.out.println("测试1 - 获取不存在用户的购物车:");
        System.out.println("   状态码: " + response1.getStatusCode());
        System.out.println("   响应: " + response1.getBody());

        // 验证返回5xx错误（服务器错误）
        assertTrue(response1.getStatusCode().is5xxServerError());

        // 测试2：测试产品API（应该能正常访问）
        ResponseEntity<String> response2 = restTemplate.getForEntity(
                "/api/products",
                String.class
        );

        System.out.println("测试2 - 获取商品列表:");
        System.out.println("   状态码: " + response2.getStatusCode());
        System.out.println("   响应包含商品数据: " +
                (response2.getBody() != null && response2.getBody().contains("product")));

        // 验证API可访问
        assertTrue(response2.getStatusCode().is2xxSuccessful());

        System.out.println("=== 集成测试完成 ===");
        System.out.println("✅ 所有测试通过");
    }
}