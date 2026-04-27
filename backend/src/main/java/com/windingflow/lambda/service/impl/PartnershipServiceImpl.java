package com.windingflow.lambda.service.impl;

import com.windingflow.lambda.common.model.DynamodbWrapper;
import com.windingflow.lambda.pojo.Partnership;
import com.windingflow.lambda.pojo.dto.Page;
import com.windingflow.lambda.pojo.dto.PartnershipQueryReq;
import com.windingflow.lambda.service.BaseDynamodbService;
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * @author xiaojunfeng
 * @description
 * @date 2022/12/31
 */
@ApplicationScoped
public class PartnershipServiceImpl extends ServiceImpl<Partnership> implements BaseDynamodbService<Partnership> {

    @ConfigProperty(name = "dynamodb.table.partnership")
    String tableName;

    @Override
    public String getTableName() {
        return tableName;
    }

    @Override
    public void registerConvertFunction() {
        this.convertFunction = Partnership::convert;
    }

    public Partnership getPartnershipByAs2Id(String myAs2Id, String partnerAs2Id) {
        return this.get(new DynamodbWrapper<Partnership>().eq("myAs2Id", myAs2Id).eq("partnerAs2Id", partnerAs2Id));
    }

    public Page<Partnership> pageQuery(PartnershipQueryReq req) {
        // 实现分页查询
        DynamodbWrapper<Partnership> queryWrapper = new DynamodbWrapper<Partnership>()
                .indexName("appIdAndMyAs2Id")
                .keq("appId", req.getAppId())
                .limit(req.getLimit()).exclusiveStartKey(req.convertExclusiveStartKey());
        if (StringUtils.isNotEmpty(req.getMyAs2Id())) {
            queryWrapper.and().beginsWith("myAs2Id", req.getMyAs2Id());
        }
        return this.page(queryWrapper);
    }

    public Page<Partnership> pageQueryByAs2Id(PartnershipQueryReq req) {
        DynamodbWrapper<Partnership> queryWrapper = new DynamodbWrapper<Partnership>()
                .indexName("myAs2IdAndTenantId")
                .keq("myAs2Id", req.getMyAs2Id())
                .and()
                .keq("tenantId", req.getTenantId())
                .limit(req.getLimit()).exclusiveStartKey(req.convertExclusiveStartKey());
        return this.page(queryWrapper);
    }

    public Page<Partnership> pageQueryByPartnerAs2Id(PartnershipQueryReq req) {
        DynamodbWrapper<Partnership> queryWrapper = new DynamodbWrapper<Partnership>()
                .indexName("partnerAs2IdAndTenantId")
                .keq("partnerAs2Id", req.getPartnerAs2Id())
                .and()
                .keq("tenantId", req.getTenantId())
                .limit(req.getLimit()).exclusiveStartKey(req.convertExclusiveStartKey());
        return this.page(queryWrapper);
    }
}
