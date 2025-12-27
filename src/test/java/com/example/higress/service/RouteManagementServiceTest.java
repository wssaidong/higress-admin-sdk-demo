package com.example.higress.service;

import com.alibaba.higress.sdk.model.PaginatedResult;
import com.alibaba.higress.sdk.model.Route;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 路由管理服务测试
 */
@SpringBootTest
class RouteManagementServiceTest {

    @Autowired
    private RouteManagementService routeManagementService;

    @Test
    void testListRoutes() {
        PaginatedResult<Route> result = routeManagementService.listRoutes();
        assertNotNull(result);
        System.out.println("路由列表: " + result.getData());
    }

    @Test
    void testAddRoute() {
         Route route = routeManagementService.addRoute(
             "test-route",
             List.of("test.example.com"),
             "/",
             "test-service.default.svc.cluster.local:8080"
         );
         assertNotNull(route);
         assertEquals("test-route", route.getName());
    }
}
