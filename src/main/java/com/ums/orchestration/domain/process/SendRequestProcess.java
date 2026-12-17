package com.ums.orchestration.domain.process;

import com.github.f4b6a3.tsid.TsidCreator;
import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendRequestProcessEntity;
import com.ums.orchestration.common.code.process.SendRequestProcessEventType;
import com.ums.orchestration.common.code.process.SendRequestProcessStatus;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;

@ToString
@Getter
public class SendRequestProcess {
    private Long id;

    private SendRequestProcessEventType eventType;
    private Long aggregateId;
    private String aggregateName;
    private String publishType;
    private String topic;
    private String processKey;
    private String payload;
    private SendRequestProcessStatus status;

    private int retryCount;

    private LocalDateTime createdAt;
    private LocalDateTime publishedAt;

    public static SendRequestProcess of(SendRequestPublishData publishData, SendRequestEventAggregate eventAggregate) {
        SendRequestProcess process = new SendRequestProcess();
        process.assignPublishData(publishData);
        process.assignAggregateData(eventAggregate);
        return process;
    }

    private void assignAggregateData(SendRequestEventAggregate eventAggregate) {
        this.eventType = eventAggregate.eventType();
        this.aggregateId = eventAggregate.aggregateId();
        this.aggregateName = eventAggregate.aggregateName();
    }

    private void assignPublishData(SendRequestPublishData publishData) {
        this.publishType = publishData.publishType();
        this.topic = publishData.topic();
        this.processKey = publishData.processKey();
        this.payload = publishData.payload();
    }

    private SendRequestProcess() {
        this.id = TsidCreator.getTsid().toLong();
        this.status = SendRequestProcessStatus.READY;
    }

    public static SendRequestProcess fromEntity(SendRequestProcessEntity entity) {
        return new SendRequestProcess(entity);
    }

    private SendRequestProcess(SendRequestProcessEntity entity) {
        this.id = entity.getId();
        this.aggregateId = entity.getAggregateId();
        this.aggregateName = entity.getAggregateName();
        this.eventType = SendRequestProcessEventType.valueOf(entity.getEventType());
        this.publishType = entity.getPublishType();
        this.processKey = entity.getProcessKey();
        this.topic = entity.getTopic();
        this.status = SendRequestProcessStatus.valueOf(entity.getStatus());
        this.payload = entity.getPayload();
        this.retryCount = entity.getRetryCount();
        this.createdAt = entity.getCreatedAt();
        this.publishedAt = entity.getPublishedAt();
    }

    public SendRequestProcessEntity toEntity() {
        return SendRequestProcessEntity.fromDomain(this);
    }

    public void markPublish() {
        this.status = SendRequestProcessStatus.PUBLISHED;
    }

    public void increaseRetryCount(){
        this.retryCount++;
    }
}
