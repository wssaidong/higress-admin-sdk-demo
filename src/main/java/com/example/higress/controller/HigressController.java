package com.example.higress.controller;

import com.alibaba.higress.sdk.model.Domain;
import com.alibaba.higress.sdk.model.PaginatedResult;
import com.alibaba.higress.sdk.model.Route;
import com.example.higress.service.DomainManagementService;
import com.example.higress.service.MultiInstanceService;
import com.example.higress.service.RouteManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * Higress 管理控制器
 */
@RestController
@RequestMapping("/api/higress")
@RequiredArgsConstructor
public class HigressController {

    private final DomainManagementService domainManagementService;
    private final RouteManagementService routeManagementService;
    private final MultiInstanceService multiInstanceService;

    // ==================== 域名管理 ====================

    /**
     * 添加域名
     */
    @PostMapping("/domains")
    public Domain addDomain(
            @RequestParam String domainName,
            @RequestParam(required = false) Boolean enableHttps,
            @RequestParam(required = false) String certIdentifier) {
        return domainManagementService.addDomain(domainName, enableHttps, certIdentifier);
    }

    /**
     * 删除域名
     */
    @DeleteMapping("/domains/{domainName}")
    public void deleteDomain(@PathVariable String domainName) {
        domainManagementService.deleteDomain(domainName);
    }

    /**
     * 获取域名列表
     */
    @GetMapping("/domains")
    public PaginatedResult<Domain> listDomains() {
        return domainManagementService.listDomains();
    }

    /**
     * 获取单个域名
     */
    @GetMapping("/domains/{domainName}")
    public Domain getDomain(@PathVariable String domainName) {
        return domainManagementService.getDomain(domainName);
    }

    /**
     * 更新域名
     */
    @PutMapping("/domains/{domainName}")
    public Domain updateDomain(
            @PathVariable String domainName,
            @RequestParam(required = false) Boolean enableHttps,
            @RequestParam(required = false) String certIdentifier) {
        return domainManagementService.updateDomain(domainName, enableHttps, certIdentifier);
    }

    // ==================== 路由管理 ====================

    /**
     * 添加路由
     */
    @PostMapping("/routes")
    public Route addRoute(
            @RequestParam String routeName,
            @RequestParam(required = false) List<String> domains,
            @RequestParam(required = false, defaultValue = "/") String path,
            @RequestParam String serviceName) {
        return routeManagementService.addRoute(routeName, domains, path, serviceName);
    }

    /**
     * 删除路由
     */
    @DeleteMapping("/routes/{routeName}")
    public void deleteRoute(@PathVariable String routeName) {
        routeManagementService.deleteRoute(routeName);
    }

    /**
     * 获取路由列表
     */
    @GetMapping("/routes")
    public PaginatedResult<Route> listRoutes() {
        return routeManagementService.listRoutes();
    }

    /**
     * 获取单个路由
     */
    @GetMapping("/routes/{routeName}")
    public Route getRoute(@PathVariable String routeName) {
        return routeManagementService.getRoute(routeName);
    }

    /**
     * 更新路由
     */
    @PutMapping("/routes/{routeName}")
    public Route updateRoute(
            @PathVariable String routeName,
            @RequestParam(required = false) List<String> domains,
            @RequestParam(required = false) String path,
            @RequestParam(required = false) String serviceName) {
        return routeManagementService.updateRoute(routeName, domains, path, serviceName);
    }

    // ==================== 多实例管理 ====================

    /**
     * 获取所有实例
     */
    @GetMapping("/instances")
    public Set<String> listInstances() {
        return multiInstanceService.listInstances();
    }

    /**
     * 向指定实例添加域名
     */
    @PostMapping("/instances/{instanceName}/domains")
    public Domain addDomainToInstance(
            @PathVariable String instanceName,
            @RequestParam String domainName,
            @RequestParam(required = false) Boolean enableHttps,
            @RequestParam(required = false) String certIdentifier) {
        return multiInstanceService.addDomainToInstance(instanceName, domainName, enableHttps, certIdentifier);
    }

    /**
     * 向指定实例添加路由
     */
    @PostMapping("/instances/{instanceName}/routes")
    public Route addRouteToInstance(
            @PathVariable String instanceName,
            @RequestParam String routeName,
            @RequestParam(required = false) List<String> domains,
            @RequestParam(required = false, defaultValue = "/") String path,
            @RequestParam String serviceName) {
        return multiInstanceService.addRouteToInstance(instanceName, routeName, domains, path, serviceName);
    }

    /**
     * 获取指定实例的域名列表
     */
    @GetMapping("/instances/{instanceName}/domains")
    public PaginatedResult<Domain> listInstanceDomains(@PathVariable String instanceName) {
        return multiInstanceService.listInstanceDomains(instanceName);
    }

    /**
     * 获取指定实例的路由列表
     */
    @GetMapping("/instances/{instanceName}/routes")
    public PaginatedResult<Route> listInstanceRoutes(@PathVariable String instanceName) {
        return multiInstanceService.listInstanceRoutes(instanceName);
    }

    /**
     * 同步域名配置
     */
    @PostMapping("/sync/domains")
    public void syncDomains(
            @RequestParam String sourceInstance,
            @RequestParam String targetInstance) {
        multiInstanceService.syncDomains(sourceInstance, targetInstance);
    }

    /**
     * 同步路由配置
     */
    @PostMapping("/sync/routes")
    public void syncRoutes(
            @RequestParam String sourceInstance,
            @RequestParam String targetInstance) {
        multiInstanceService.syncRoutes(sourceInstance, targetInstance);
    }
}
