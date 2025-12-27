package com.example.higress.service;

import cn.hutool.core.util.StrUtil;
import com.alibaba.higress.sdk.model.CommonPageQuery;
import com.alibaba.higress.sdk.model.Domain;
import com.alibaba.higress.sdk.model.PaginatedResult;
import com.alibaba.higress.sdk.service.DomainService;
import com.alibaba.higress.sdk.service.HigressServiceProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 域名管理服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DomainManagementService {

    private final HigressServiceProvider higressServiceProvider;

    /**
     * 添加域名
     */
    public Domain addDomain(String domainName, Boolean enableHttps, String certIdentifier) {
        DomainService domainService = higressServiceProvider.domainService();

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
        log.info("添加域名成功: {}", domainName);
        return domain;
    }

    /**
     * 删除域名
     */
    public void deleteDomain(String domainName) {
        DomainService domainService = higressServiceProvider.domainService();
        domainService.delete(domainName);
        log.info("删除域名成功: {}", domainName);
    }

    /**
     * 获取域名列表
     */
    public PaginatedResult<Domain> listDomains() {
        DomainService domainService = higressServiceProvider.domainService();
        // 使用默认分页参数
        CommonPageQuery pageQuery = new CommonPageQuery(1, 100);
        return domainService.list(pageQuery);
    }

    /**
     * 获取单个域名
     */
    public Domain getDomain(String domainName) {
        DomainService domainService = higressServiceProvider.domainService();
        return domainService.query(domainName);
    }

    /**
     * 更新域名
     */
    public Domain updateDomain(String domainName, Boolean enableHttps, String certIdentifier) {
        DomainService domainService = higressServiceProvider.domainService();

        Domain.DomainBuilder builder = Domain.builder()
                .name(domainName);

        if (enableHttps != null) {
            builder.enableHttps(enableHttps ? "on" : "off");
        }

        if (StrUtil.isNotBlank(certIdentifier)) {
            builder.certIdentifier(certIdentifier);
        }

        Domain domain = builder.build();
        domainService.put(domain);
        log.info("更新域名成功: {}", domainName);
        return domain;
    }
}
