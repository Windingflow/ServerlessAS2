package com.windingflow.lambda.service.impl;

import com.windingflow.lambda.common.exception.AS2Exception;
import com.windingflow.lambda.common.model.DynamodbWrapper;
import com.windingflow.lambda.pojo.TrackLog;
import com.windingflow.lambda.pojo.dto.Page;
import com.windingflow.lambda.pojo.dto.TrackLogQueryReq;
import com.windingflow.lambda.service.BaseDynamodbService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/2/10
 */
@ApplicationScoped
@Slf4j
public class TrackLogServiceImpl extends ServiceImpl<TrackLog> implements BaseDynamodbService<TrackLog> {

    @ConfigProperty(name = "dynamodb.table.tracklog")
    String tableName;

    @Override
    public String getTableName() {
        return tableName;
    }

    @Override
    public void registerConvertFunction() throws AS2Exception {
        this.convertFunction = TrackLog::convert;
    }

    public Page<TrackLog> queryById(TrackLogQueryReq req) {
        DynamodbWrapper<TrackLog> queryWrapper = new DynamodbWrapper<TrackLog>()
                .keq("id", req.getId())
                .limit(req.getLimit()).exclusiveStartKey(req.convertExclusiveStartKey());
        return this.page(queryWrapper);
    }

    public Page<TrackLog> pageQuery(TrackLogQueryReq req) {
        DynamodbWrapper<TrackLog> queryWrapper = new DynamodbWrapper<TrackLog>()
                .indexName("appIdAndGmtCreate")
                .keq("appId", req.getAppId())
                .limit(req.getLimit()).exclusiveStartKey(req.convertExclusiveStartKey());
        return getTrackLogPage(req, queryWrapper);
    }

    public Page<TrackLog> pageQueryByMyAs2Id(TrackLogQueryReq req) {
        DynamodbWrapper<TrackLog> queryWrapper = new DynamodbWrapper<TrackLog>()
                .indexName("appIdAndMyAs2IdAndGmtCreate")
                .keq("appIdAndMyAs2Id", req.getAppIdAndMyAs2Id())
                .limit(req.getLimit()).exclusiveStartKey(req.convertExclusiveStartKey());
        return getTrackLogPage(req, queryWrapper);
    }

    private Page<TrackLog> getTrackLogPage(TrackLogQueryReq req, DynamodbWrapper<TrackLog> queryWrapper) {
        if (req.getStart() != null && req.getEnd() == null) {
            queryWrapper.and().kgte("gmtCreate", req.getStart());
        } else if (req.getEnd() != null && req.getStart() == null) {
            queryWrapper.and().klte("gmtCreate", req.getEnd());
        } else if (req.getStart() != null) {
            queryWrapper.and().between("gmtCreate", "start", "end", req.getStart(), req.getEnd());
        }
        return this.page(queryWrapper);
    }

    public TrackLog getById(String id) {
        return this.get(new DynamodbWrapper<TrackLog>().eq("id", id));
    }

    public TrackLog getByBucketNameAndKey(String bucketName, String key) {
        DynamodbWrapper<TrackLog> queryWrapper = new DynamodbWrapper<TrackLog>()
                .indexName("bucketNameAndEdiUrl")
                .keq("bucketName", bucketName)
                .and()
                .keq("ediUrl", key)
                .limit(1).exclusiveStartKey(null);
        Page<TrackLog> logs = this.page(queryWrapper);
        if (logs == null || logs.getSize() == 0) {
            return null;
        }
        return logs.getRecords().get(0);
    }

    public Page<TrackLog> pageQueryByAppIdAndStatusAndTime(TrackLogQueryReq req) {
        DynamodbWrapper<TrackLog> queryWrapper = new DynamodbWrapper<TrackLog>()
                .indexName("appIdAndStatusAndGmtCreate")
                .keq("appIdAndStatus", req.getAppIdAndStatus())
                .limit(req.getLimit()).exclusiveStartKey(req.convertExclusiveStartKey());
        return getTrackLogPage(req, queryWrapper);
    }


}
