package com.example.higress.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.higress.sdk.model.PaginatedResult;
import com.alibaba.higress.sdk.model.Route;
import com.alibaba.higress.sdk.model.route.RoutePredicate;
import com.alibaba.higress.sdk.model.route.RoutePredicateTypeEnum;
import com.alibaba.higress.sdk.model.route.UpstreamService;
import com.alibaba.higress.sdk.model.RoutePageQuery;
import com.alibaba.higress.sdk.service.HigressServiceProvider;
import com.alibaba.higress.sdk.service.RouteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * 路由管理服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RouteManagementService {

    private final HigressServiceProvider higressServiceProvider;

    /**
     * 添加路由
     */
    public Route addRoute(String routeName, java.util.List<String> domains, String path, String serviceName) {
        RouteService routeService = higressServiceProvider.routeService();

        Route.RouteBuilder builder = Route.builder()
                .name(routeName);

        if (CollUtil.isNotEmpty(domains)) {
            builder.domains(domains);
        }

        if (StrUtil.isNotBlank(path)) {
            builder.path(RoutePredicate.builder()
                    .matchType(RoutePredicateTypeEnum.PRE.name())
                    .matchValue(path)
                    .build());
        }

        if (StrUtil.isNotBlank(serviceName)) {
            builder.services(Collections.singletonList(
                    UpstreamService.builder()
                            .name(serviceName)
                            .build()
            ));
        }

        Route route = builder.build();
        routeService.add(route);
        log.info("添加路由成功: {}", routeName);
        return route;
    }

    /**
     * 删除路由
     */
    public void deleteRoute(String routeName) {
        RouteService routeService = higressServiceProvider.routeService();
        routeService.delete(routeName);
        log.info("删除路由成功: {}", routeName);
    }

    /**
     * 获取路由列表
     */
    public PaginatedResult<Route> listRoutes() {
        RouteService routeService = higressServiceProvider.routeService();
        // 使用默认分页参数
        RoutePageQuery pageQuery = new RoutePageQuery();
        return routeService.list(pageQuery);
    }

    /**
     * 获取单个路由
     */
    public Route getRoute(String routeName) {
        RouteService routeService = higressServiceProvider.routeService();
        return routeService.query(routeName);
    }

    /**
     * 更新路由
     */
    public Route updateRoute(String routeName, java.util.List<String> domains, String path, String serviceName) {
        RouteService routeService = higressServiceProvider.routeService();

        Route.RouteBuilder builder = Route.builder()
                .name(routeName);

        if (CollUtil.isNotEmpty(domains)) {
            builder.domains(domains);
        }

        if (StrUtil.isNotBlank(path)) {
            builder.path(RoutePredicate.builder()
                    .matchType(RoutePredicateTypeEnum.PRE.name())
                    .matchValue(path)
                    .build());
        }

        if (StrUtil.isNotBlank(serviceName)) {
            builder.services(Collections.singletonList(
                    UpstreamService.builder()
                            .name(serviceName)
                            .build()
            ));
        }

        Route route = builder.build();
        routeService.update(route);
        log.info("更新路由成功: {}", routeName);
        return route;
    }
}
