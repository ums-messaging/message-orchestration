package com.ums.orchestration.adaptor.out.persistance.jpa.entity;

import com.ums.orchestration.domain.process.SendRequestProcess;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Persistable;

import java.time.LocalDateTime;

@Entity
@Table(name = "send_request_process",
        uniqueConstraints = {
                @UniqueConstraint(
                        name="uq_event_aggregate_key",
                        columnNames = {"event_type", "aggregate_id"}
                )}
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SendRequestProcessEntity implements Persistable<Long> {
    @Id
    private Long id;
    private Long aggregateId;
    private String aggregateName;
    private String eventType;
    private String publishType;
    private String topic;
    private String processKey;
    private String status;

    @Lob
    @Column
    private String payload;
    private Integer retryCount;
    private LocalDateTime createdAt;
    private LocalDateTime publishedAt;

    @Transient
    private boolean isNew;

    private SendRequestProcessEntity(SendRequestProcess process) {
        this.id = process.getId();
        this.aggregateId = process.getAggregateId();
        this.aggregateName = process.getAggregateName();
        this.eventType = process.getEventType().code();
        this.publishType = process.getPublishType();
        this.topic = process.getTopic();
        this.processKey = process.getProcessKey();
        this.status = process.getStatus().name();
        this.payload = process.getPayload();
        this.retryCount = process.getRetryCount();
        this.createdAt = process.getCreatedAt();
        this.publishedAt = process.getPublishedAt();
    }

    public static SendRequestProcessEntity fromDomain(SendRequestProcess process) {
        SendRequestProcessEntity entity = new SendRequestProcessEntity(process);
        return entity;
    }

    public SendRequestProcess toDomain() {
        return SendRequestProcess.fromEntity(this);
    }

    public SendRequestProcessEntity updateStatus(String status) {
        this.status = status;
        return this;
    }

    public void updatePublishedAt(LocalDateTime publishedAt) {
        if(publishedAt != null) {
            this.publishedAt = publishedAt;
        }
    }

    public void updateRetryCount(int retryCount) {
        this.retryCount = retryCount;
    }

    @Override
    public boolean isNew() {
        return this.createdAt == null;
    }

    @PrePersist
    public void prePersist() {
        if(this.createdAt != null) {
            isNew = false;
            return;
        }
        this.isNew = true;
        this.createdAt = LocalDateTime.now();
    }
}
