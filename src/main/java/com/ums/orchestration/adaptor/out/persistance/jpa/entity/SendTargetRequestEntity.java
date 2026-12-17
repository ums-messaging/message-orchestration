package com.ums.orchestration.adaptor.out.persistance.jpa.entity;

import com.github.f4b6a3.tsid.TsidCreator;
import com.ums.orchestration.common.code.target.SendTargetRequestStatusCode;
import com.ums.orchestration.domain.target.SendTargetRequest;
import com.ums.orchestration.domain.target.group.DomainGroup;
import com.ums.orchestration.domain.target.receiver.Receiver;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Persistable;

import java.time.LocalDateTime;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table( name = "send_target_request",
        uniqueConstraints = {
        @UniqueConstraint(
                name="uq_target_key",
                columnNames = {"send_request_id", "target_key"}
        ),
        @UniqueConstraint(
                name = "uq_target_email",
                columnNames = {"send_request_id", "email"}
        )
    }
)
public class SendTargetRequestEntity implements Persistable<Long> {
    @Id
    private Long id;

    private String targetKey;
    private String targetName;
    private String contact;

    private Long groupId;
    private String groupKey;
    private Integer retryCount;

    private String status;
    private String resultCode;
    private String resultMessage;

    @Column(name = "message_variable", length = 4000)
    private String messageVariable;

    private LocalDateTime createdAt;
    private LocalDateTime sendStartedAt;
    private LocalDateTime sendEndedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "send_request_id", nullable = false)
    private SendRequestEntity sendRequest;

    @Transient
    private boolean isNew;

    public static SendTargetRequestEntity fromDomain(SendTargetRequest domain) {
        SendTargetRequestEntity entity = new SendTargetRequestEntity(domain);
        entity.generateId(domain.getId());
        entity.assignDomainGroup(domain.getGroup());
        entity.assignMessageVariable(domain.toMessageVariable());
        entity.assignReceiver(domain.getReceiver());
        entity.assignStatus(domain.getState());
        return entity;
    }

    private SendTargetRequestEntity(SendTargetRequest domain) {
        this.id = domain.getId();
        this.targetKey = domain.getReceiver().getTargetKey();
        this.targetName = domain.getReceiver().getName();
        this.contact = domain.getReceiver().getContact();
        this.groupId = domain.getGroup().groupId();
        this.groupKey = domain.getGroup().groupKey();
        this.status = domain.getState().code();
        this.retryCount = domain.getRetryCount();
        this.resultCode = domain.getResultCode();
        this.resultMessage = domain.getResultMessage();
        this.messageVariable = domain.toMessageVariable();
        this.createdAt = domain.getCreatedAt();
        this.sendStartedAt = domain.getSendStartAt();
        this.sendEndedAt = domain.getSendEndAt();
    }

    public SendTargetRequest toDomain(Long sendRequestId) {
        return SendTargetRequest.fromEntity(sendRequestId, this);
    }

    private void assignStatus(SendTargetRequestStatusCode state) {
        this.status = state.code();
    }

    private void assignReceiver(Receiver receiver) {
        this.targetKey = receiver.getTargetKey();
        this.targetName = receiver.getName();
        this.contact = receiver.getContact();
    }

    private void assignMessageVariable(String messageVariable) {
        this.messageVariable = messageVariable;
    }


    private void assignDomainGroup(DomainGroup group) {
        this.groupId = group.groupId();
        this.groupKey = group.groupKey();
    }

    private void generateId(Long id) {
        if(id != null) {
            this.id = id;
            return;
        }
        this.id = TsidCreator.getTsid().toLong();
    }

    @Override
    public boolean isNew() {
        return this.createdAt == null;
    }

    @PrePersist
    public void prePersist() {
        this.status = SendTargetRequestStatusCode.CREATE.code();
        this.createdAt = LocalDateTime.now();
        this.isNew = true;
    }

    @PostLoad
    @PostPersist
    public void postLoad(){
        this.isNew = false;
    }

    public SendTargetRequestEntity assignSendRequest(SendRequestEntity sendRequest) {
        this.sendRequest = sendRequest;
        return this;
    }
}
