// AuthControllerTest.java - 根据你的实际代码修改
package com.auth.controller;

import com.auth.dto.LoginRequest;
import com.auth.dto.RegisterRequest;
import com.auth.entity.User;
import com.auth.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthController authController;

    @Test
    void testLogin_Success() {
        // 根据你的UserService实际代码，validateUser返回boolean
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("password123");

        // 模拟验证成功
        when(userService.validateUser("testuser", "password123")).thenReturn(true);

        // 模拟获取用户信息
        User mockUser = new User();
        mockUser.setId(1001L);
        mockUser.setUsername("testuser");
        mockUser.setEmail("test@example.com");
        when(userService.getUserByUsername("testuser")).thenReturn(Optional.of(mockUser));

        // 执行登录
        ResponseEntity<?> response = authController.login(request);

        // 验证
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        // 输出结果
        System.out.println("✅ testLogin_Success 通过");
        System.out.println("   状态码: " + response.getStatusCode());
        System.out.println("   响应内容: " + response.getBody());
    }

    @Test
    void testLogin_WrongPassword() {
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("wrongpassword");

        // 模拟密码错误
        when(userService.validateUser("testuser", "wrongpassword")).thenReturn(false);

        ResponseEntity<?> response = authController.login(request);

        // 应该是400错误
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        System.out.println("✅ testLogin_WrongPassword 通过");
        System.out.println("   正确返回错误: " + response.getBody());
    }

    @Test
    void testRegister_Success() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("newuser");
        request.setPassword("password123");
        request.setEmail("new@example.com");

        User mockUser = new User();
        mockUser.setId(1002L);
        mockUser.setUsername("newuser");
        mockUser.setEmail("new@example.com");

        // 模拟注册
        when(userService.registerUser("newuser", "password123", "new@example.com"))
                .thenReturn(mockUser);

        ResponseEntity<?> response = authController.register(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        System.out.println("✅ testRegister_Success 通过");
        System.out.println("   新用户注册成功");
    }

    @Test
    void testRegister_UsernameExists() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("existinguser");
        request.setPassword("password123");
        request.setEmail("existing@example.com");

        // 模拟用户名已存在
        when(userService.registerUser(anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("用户名已存在"));

        ResponseEntity<?> response = authController.register(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        System.out.println("✅ testRegister_UsernameExists 通过");
        System.out.println("   正确检测用户名已存在");
    }
}