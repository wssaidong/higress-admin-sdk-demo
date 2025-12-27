package com.example.higress.config;

import com.alibaba.higress.sdk.config.HigressServiceConfig;
import com.alibaba.higress.sdk.service.HigressServiceProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Higress 服务提供者配置
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class HigressServiceProviderConfig {

    private final HigressProperties higressProperties;

    /**
     * 创建默认的 Higress 服务提供者
     */
    @Bean(name = "defaultHigressServiceProvider")
    public HigressServiceProvider defaultHigressServiceProvider() {
        HigressProperties.InstanceConfig config = higressProperties.getDefaultInstance();
        return createProvider(config, "default");
    }

    /**
     * Higress 实例管理器
     */
    @Bean
    public HigressInstanceManager higressInstanceManager() {
        HigressInstanceManager manager = new HigressInstanceManager();

        // 注册默认实例
        HigressServiceProvider defaultProvider = defaultHigressServiceProvider();
        manager.registerInstance("default", defaultProvider);
        log.info("注册 Higress 实例: default");

        // 注册其他实例
        higressProperties.getInstances().forEach((name, config) -> {
            HigressServiceProvider provider = createProvider(config, name);
            manager.registerInstance(name, provider);
            log.info("注册 Higress 实例: {}", name);
        });

        return manager;
    }

    /**
     * 根据配置创建服务提供者
     */
    private HigressServiceProvider createProvider(HigressProperties.InstanceConfig config, String instanceName) {
        HigressServiceConfig.Builder builder = HigressServiceConfig.builder()
                .withKubeConfigPath(config.getKubeConfigPath());

        if (config.getNamespace() != null) {
            builder.withControllerNamespace(config.getNamespace());
        }

        HigressServiceConfig serviceConfig = builder.build();
        try {
            return HigressServiceProvider.create(serviceConfig);
        } catch (IOException e) {
            throw new RuntimeException("创建 Higress 服务提供者失败: " + instanceName, e);
        }
    }

    /**
     * Higress 实例管理器
     */
    public static class HigressInstanceManager {
        private final ConcurrentHashMap<String, HigressServiceProvider> providers = new ConcurrentHashMap<>();

        /**
         * 注册实例
         */
        public void registerInstance(String instanceName, HigressServiceProvider provider) {
            providers.put(instanceName, provider);
        }

        /**
         * 获取服务提供者
         */
        public HigressServiceProvider getProvider(String instanceName) {
            HigressServiceProvider provider = providers.get(instanceName);
            if (provider == null) {
                throw new IllegalArgumentException("Higress 实例不存在: " + instanceName);
            }
            return provider;
        }

        /**
         * 获取所有实例名称
         */
        public java.util.Set<String> listInstances() {
            return providers.keySet();
        }

        /**
         * 检查实例是否存在
         */
        public boolean hasInstance(String instanceName) {
            return providers.containsKey(instanceName);
        }
    }
}
