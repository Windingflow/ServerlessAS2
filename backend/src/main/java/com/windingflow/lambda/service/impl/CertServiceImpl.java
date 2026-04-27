package com.windingflow.lambda.service.impl;

import com.windingflow.lambda.common.exception.AS2Exception;
import com.windingflow.lambda.common.model.DynamodbWrapper;
import com.windingflow.lambda.pojo.Cert;
import com.windingflow.lambda.pojo.dto.CertQueryReq;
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
public class CertServiceImpl extends ServiceImpl<Cert> implements BaseDynamodbService<Cert> {

    @ConfigProperty(name = "dynamodb.table.cert")
    String tableName;

    @Override
    public String getTableName() {
        return tableName;
    }


    @Override
    public void registerConvertFunction() throws AS2Exception {
        this.convertFunction = Cert::convert;
    }

    public Cert getCertByAs2Id(String myAs2Id, String partnerAs2Id) throws AS2Exception {
        return this.get(new DynamodbWrapper<Cert>().eq("myAs2Id", myAs2Id).eq("partnerAs2Id", partnerAs2Id));
    }

    public Page<Cert> pageQuery(CertQueryReq req) {
        DynamodbWrapper<Cert> queryWrapper = new DynamodbWrapper<Cert>()
                .indexName("appIdAndMyAs2Id")
                .keq("appId", req.getAppId())
                .limit(req.getLimit()).exclusiveStartKey(req.convertExclusiveStartKey());
        if (StringUtils.isNotEmpty(req.getMyAs2Id())) {
            queryWrapper.and().beginsWith("myAs2Id", req.getMyAs2Id());
        }
        return this.page(queryWrapper);
    }

}
