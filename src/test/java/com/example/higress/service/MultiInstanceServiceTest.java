package com.example.higress.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 多实例管理服务测试
 */
@SpringBootTest
class MultiInstanceServiceTest {

    @Autowired
    private MultiInstanceService multiInstanceService;

    @Test
    void testListInstances() {
        Set<String> instances = multiInstanceService.listInstances();
        assertNotNull(instances);
        System.out.println("实例列表: " + instances);
        // 默认应该有 default 实例
        assertTrue(instances.contains("default"));
    }
}
