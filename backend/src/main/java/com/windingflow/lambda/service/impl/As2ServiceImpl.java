package com.windingflow.lambda.service.impl;

import com.windingflow.lambda.common.exception.AS2Exception;
import com.windingflow.lambda.common.model.DynamodbWrapper;
import com.windingflow.lambda.pojo.As2;
import com.windingflow.lambda.pojo.dto.As2QueryReq;
import com.windingflow.lambda.pojo.dto.Page;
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
public class As2ServiceImpl extends ServiceImpl<As2> implements BaseDynamodbService<As2> {

    @ConfigProperty(name = "dynamodb.table.as2")
    String tableName;

    @Override
    public String getTableName() {
        return tableName;
    }


    @Override
    public void registerConvertFunction() throws AS2Exception {
        this.convertFunction = As2::convert;
    }

    public As2 getByTenantIdAndAs2Id(String tenantId, String as2Id) {
        return this.get(new DynamodbWrapper<As2>().eq("tenantId", tenantId).eq("as2Id", as2Id));
    }


    public Page<As2> pageQuery(As2QueryReq req) {
        DynamodbWrapper<As2> queryWrapper = new DynamodbWrapper<As2>()
                .indexName("appIdAndMyAs2Id")
                .keq("appId", req.getAppId())
                .limit(req.getLimit()).exclusiveStartKey(req.convertExclusiveStartKey());
        if (StringUtils.isNotEmpty(req.getAs2Id())) {
            queryWrapper.and().beginsWith("as2Id", req.getAs2Id());
        }
        return this.page(queryWrapper);
    }


}
