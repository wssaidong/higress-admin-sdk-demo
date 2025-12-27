package com.example.higress.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Higress 配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "higress")
public class HigressProperties {

    /**
     * 默认实例配置
     */
    private InstanceConfig defaultInstance = new InstanceConfig();

    /**
     * 多实例配置
     */
    private Map<String, InstanceConfig> instances = new HashMap<>();

    /**
     * 实例配置
     */
    @Data
    public static class InstanceConfig {
        /**
         * KubeConfig 文件路径
         */
        private String kubeConfigPath;

        /**
         * 命名空间
         */
        private String namespace = "higress-system";

        /**
         * KubeConfig 上下文名称
         */
        private String context;
    }
}
