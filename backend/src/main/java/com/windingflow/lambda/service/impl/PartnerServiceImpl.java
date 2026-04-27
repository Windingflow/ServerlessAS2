package com.windingflow.lambda.service.impl;

import com.windingflow.lambda.common.exception.AS2Exception;
import com.windingflow.lambda.common.model.DynamodbWrapper;
import com.windingflow.lambda.pojo.Partner;
import com.windingflow.lambda.pojo.dto.Page;
import com.windingflow.lambda.pojo.dto.PartnerQueryReq;
import com.windingflow.lambda.service.BaseDynamodbService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * @author xiaojunfeng
 * @description
 * @date 2022/12/31
 */
@ApplicationScoped
@Slf4j
public class PartnerServiceImpl extends ServiceImpl<Partner> implements BaseDynamodbService<Partner> {

    @ConfigProperty(name = "dynamodb.table.partner")
    String tableName;

    @Override
    public String getTableName() {
        return tableName;
    }

    @Override
    public void registerConvertFunction() throws AS2Exception {
        this.convertFunction = Partner::convert;
    }

    public Partner getByTenantIdAndAs2Id(String tenantId, String as2Id) {
        return this.get(new DynamodbWrapper<Partner>()
                .eq("tenantId", tenantId).eq("as2Id", as2Id));
    }

    public Page<Partner> pageQuery(PartnerQueryReq req) {
        log.info("limit={}", req.getLimit());
        DynamodbWrapper<Partner> queryWrapper = new DynamodbWrapper<Partner>()
                .indexName("appIdAndMyAs2Id")
                .keq("appId", req.getAppId())
                .limit(req.getLimit()).exclusiveStartKey(req.convertExclusiveStartKey());
        if (StringUtils.isNotEmpty(req.getAs2Id())) {
            queryWrapper.and().beginsWith("as2Id", req.getAs2Id());
        }
        return this.page(queryWrapper);
    }


}
