package com.example.higress.service;

import com.alibaba.higress.sdk.model.Domain;
import com.alibaba.higress.sdk.model.PaginatedResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 域名管理服务测试
 */
@SpringBootTest
class DomainManagementServiceTest {

    @Autowired
    private DomainManagementService domainManagementService;

    @Test
    void testListDomains() {
        PaginatedResult<Domain> result = domainManagementService.listDomains();
        assertNotNull(result);
        System.out.println("域名列表: " + result.getData());
    }

    @Test
    void testAddDomain() {
        // 注意：此测试需要实际的 K8s 环境才能运行
        // Domain domain = domainManagementService.addDomain("test.example.com", false, null, null);
        // assertNotNull(domain);
        // assertEquals("test.example.com", domain.getName());
    }
}
