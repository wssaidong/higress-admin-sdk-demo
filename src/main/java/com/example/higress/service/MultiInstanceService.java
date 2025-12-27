package com.example.higress.service;

import cn.hutool.core.util.StrUtil;
import com.alibaba.higress.sdk.model.CommonPageQuery;
import com.alibaba.higress.sdk.model.Domain;
import com.alibaba.higress.sdk.model.PaginatedResult;
import com.alibaba.higress.sdk.model.Route;
import com.alibaba.higress.sdk.model.RoutePageQuery;
import com.alibaba.higress.sdk.model.route.RoutePredicate;
import com.alibaba.higress.sdk.model.route.RoutePredicateTypeEnum;
import com.alibaba.higress.sdk.model.route.UpstreamService;
import com.alibaba.higress.sdk.service.DomainService;
import com.alibaba.higress.sdk.service.HigressServiceProvider;
import com.alibaba.higress.sdk.service.RouteService;
import com.example.higress.config.HigressServiceProviderConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * 多实例管理服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MultiInstanceService {

    private final HigressServiceProviderConfig.HigressInstanceManager instanceManager;

    /**
     * 获取所有实例名称
     */
    public Set<String> listInstances() {
        return instanceManager.listInstances();
    }

    /**
     * 向指定实例添加域名
     */
    public Domain addDomainToInstance(String instanceName, String domainName, Boolean enableHttps, String certIdentifier) {
        HigressServiceProvider provider = instanceManager.getProvider(instanceName);
        DomainService domainService = provider.domainService();

        Domain.DomainBuilder builder = Domain.builder()
                .name(domainName);

        if (enableHttps != null) {
            builder.enableHttps(enableHttps ? "on" : "off");
        }

        if (StrUtil.isNotBlank(certIdentifier)) {
            builder.certIdentifier(certIdentifier);
        }

        Domain domain = builder.build();
        domainService.add(domain);
        log.info("实例 {} 添加域名成功: {}", instanceName, domainName);
        return domain;
    }

    /**
     * 向指定实例添加路由
     */
    public Route addRouteToInstance(String instanceName, String routeName, List<String> domains, String path, String serviceName) {
        HigressServiceProvider provider = instanceManager.getProvider(instanceName);
        RouteService routeService = provider.routeService();

        Route.RouteBuilder builder = Route.builder()
                .name(routeName);

        if (domains != null && !domains.isEmpty()) {
            builder.domains(domains);
        }

        if (path != null && !path.isEmpty()) {
            builder.path(RoutePredicate.builder()
                    .matchType(RoutePredicateTypeEnum.PRE.name())
                    .matchValue(path)
                    .build());
        }

        if (serviceName != null && !serviceName.isEmpty()) {
            builder.services(Collections.singletonList(
                    UpstreamService.builder()
                            .name(serviceName)
                            .build()
            ));
        }

        Route route = builder.build();
        routeService.add(route);
        log.info("实例 {} 添加路由成功: {}", instanceName, routeName);
        return route;
    }

    /**
     * 获取指定实例的域名列表
     */
    public PaginatedResult<Domain> listInstanceDomains(String instanceName) {
        HigressServiceProvider provider = instanceManager.getProvider(instanceName);
        CommonPageQuery pageQuery = new CommonPageQuery(1, 100);
        return provider.domainService().list(pageQuery);
    }

    /**
     * 获取指定实例的路由列表
     */
    public PaginatedResult<Route> listInstanceRoutes(String instanceName) {
        HigressServiceProvider provider = instanceManager.getProvider(instanceName);
        RoutePageQuery pageQuery = new RoutePageQuery();
        return provider.routeService().list(pageQuery);
    }

    /**
     * 跨实例同步域名配置
     */
    public void syncDomains(String sourceInstance, String targetInstance) {
        HigressServiceProvider sourceProvider = instanceManager.getProvider(sourceInstance);
        HigressServiceProvider targetProvider = instanceManager.getProvider(targetInstance);

        CommonPageQuery pageQuery = new CommonPageQuery(1, 100);
        List<Domain> domains = sourceProvider.domainService().list(pageQuery).getData();
        for (Domain domain : domains) {
            try {
                targetProvider.domainService().add(domain);
                log.info("同步域名 {} 从 {} 到 {}", domain.getName(), sourceInstance, targetInstance);
            } catch (Exception e) {
                try {
                    targetProvider.domainService().put(domain);
                    log.info("更新域名 {} 从 {} 到 {}", domain.getName(), sourceInstance, targetInstance);
                } catch (Exception ex) {
                    log.error("同步域名失败: {}", domain.getName(), ex);
                }
            }
        }
    }

    /**
     * 跨实例同步路由配置
     */
    public void syncRoutes(String sourceInstance, String targetInstance) {
        HigressServiceProvider sourceProvider = instanceManager.getProvider(sourceInstance);
        HigressServiceProvider targetProvider = instanceManager.getProvider(targetInstance);

        RoutePageQuery pageQuery = new RoutePageQuery();
        List<Route> routes = sourceProvider.routeService().list(pageQuery).getData();
        for (Route route : routes) {
            try {
                targetProvider.routeService().add(route);
                log.info("同步路由 {} 从 {} 到 {}", route.getName(), sourceInstance, targetInstance);
            } catch (Exception e) {
                try {
                    targetProvider.routeService().update(route);
                    log.info("更新路由 {} 从 {} 到 {}", route.getName(), sourceInstance, targetInstance);
                } catch (Exception ex) {
                    log.error("同步路由失败: {}", route.getName(), ex);
                }
            }
        }
    }

    /**
     * 向所有实例添加域名
     */
    public void addDomainToAllInstances(String domainName, Boolean enableHttps, String certIdentifier) {
        Set<String> instances = instanceManager.listInstances();
        for (String instanceName : instances) {
            try {
                addDomainToInstance(instanceName, domainName, enableHttps, certIdentifier);
            } catch (Exception e) {
                log.error("实例 {} 添加域名失败: {}", instanceName, domainName, e);
            }
        }
    }

    /**
     * 向所有实例添加路由
     */
    public void addRouteToAllInstances(String routeName, List<String> domains, String path, String serviceName) {
        Set<String> instances = instanceManager.listInstances();
        for (String instanceName : instances) {
            try {
                addRouteToInstance(instanceName, routeName, domains, path, serviceName);
            } catch (Exception e) {
                log.error("实例 {} 添加路由失败: {}", instanceName, routeName, e);
            }
        }
    }
}
