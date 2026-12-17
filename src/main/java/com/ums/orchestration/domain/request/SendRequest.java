package com.ums.orchestration.domain.request;

import com.github.f4b6a3.tsid.TsidCreator;

import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendRequestEntity;
import com.ums.orchestration.application.requests.command.SendRequestCreateCommand;
import com.ums.orchestration.common.code.process.SendRequestProcessEventType;
import com.ums.orchestration.common.code.request.ChannelType;
import com.ums.orchestration.application.common.mapper.EnumMapperValue;
import com.ums.orchestration.common.code.target.SendTargetRequestStatusCode;
import com.ums.orchestration.domain.common.exception.code.SendRequestErrorCode;
import com.ums.orchestration.common.code.request.SendRequestEventCode;
import com.ums.orchestration.common.code.request.SendRequestStatus;
import com.ums.orchestration.domain.process.SendRequestEventAggregate;
import com.ums.orchestration.domain.request.customer.CustomerRequestKey;
import com.ums.orchestration.domain.request.state.SendRequestCreateState;
import com.ums.orchestration.domain.request.state.SendRequestReadyState;
import com.ums.orchestration.domain.request.state.SendRequestState;
import com.ums.orchestration.domain.common.exception.SendRequestDomainException;
import com.ums.orchestration.domain.schedule.Schedule;
import com.ums.orchestration.domain.target.SendTargetResultList;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@ToString
@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SendRequest {
    private Long id;
    private Long scheduleId;
    private Long uploadId;

    private ChannelType channelType;

    private SendRequestState state;
    private String resultMessage;
    private CustomerRequestKey customerRequestKey;

    private int retryCount;
    private int groupCount;
    private int partitionSize;

    private LocalDateTime createdAt;
    private LocalDateTime uploadedAt;
    private LocalDateTime requestedAt;
    private LocalDateTime sendStartedAt;
    private LocalDateTime sendEndedAt;

    public static SendRequest of(CustomerRequestKey customerKey, SendRequestCreateCommand command, int partitionSize) {
        SendRequest request = new SendRequest(command);
        request.assignCustomerKey(customerKey);
        request.getRetryCountOrDefault(command.requestRetryCount(), command.configuredRetryCount());
        request.assignPartitionSize(partitionSize);
        return request;
    }

    private void getRetryCountOrDefault(int requestRetryCount, int configuredRetryCount) {
        this.retryCount = requestRetryCount == 0 ? configuredRetryCount : requestRetryCount;
    }

    private SendRequest(SendRequestCreateCommand command) {
        this.id = command.sendRequestId();
        this.scheduleId = command.scheduleId();
        this.uploadId = command.uploadId();
        this.channelType = command.channelType();
        this.state = new SendRequestCreateState();
    }

    private void assignCustomerKey(CustomerRequestKey customerRequestKey) {
        this.customerRequestKey = Optional.ofNullable(customerRequestKey)
                .orElseThrow(() ->
                        SendRequestDomainException.of(SendRequestErrorCode.DUPLICATED_CUSTOMER_KEY));
    }

    public boolean requestSend(Schedule schedule) {
        initializeRequestedAt();
        schedule.checkExecutableSchedule(this.requestedAt);
        publishEvent(SendRequestEventCode.SEND_REQUEST_REQUESTED);
        return true;
    }

    private void initializeRequestedAt() {
        this.requestedAt = LocalDateTime.now();
    }

    public String customerRequestId() {
        return Optional.ofNullable(customerRequestKey)
                .map(CustomerRequestKey::getCustomerkey)
                .orElse(null);
    }

    public String customerId() {
        return Optional.ofNullable(customerRequestKey)
                .map(CustomerRequestKey::getCustomerId)
                .orElse(null);
    }

    public static SendRequest fromEntity(SendRequestEntity entity) {
        return new SendRequest(entity);
    }

    private SendRequest(SendRequestEntity entity) {
        this.id = entity.getId();
        this.scheduleId = entity.getSchedule().getId();
        this.uploadId = entity.getSendRequestUpload().getId();
        this.channelType = ChannelType.valueOf(entity.getChannelType());
        this.customerRequestKey = CustomerRequestKey.of(entity.getCustomerId(), entity.getCustomerKey());
        this.createdAt = entity.getCreatedAt();
        this.requestedAt = entity.getRequestedAt();
        this.sendStartedAt = entity.getSendStartedAt();
        this.sendEndedAt = entity.getSendEndedAt();
        this.uploadedAt = entity.getUploadedAt();
        this.partitionSize = entity.getPartitionSize();
        this.groupCount = entity.getGroupCount();
        this.state = SendRequestStatus.valueOf(entity.getStatus()).createStatus();
    }

    public SendRequestEntity toEntity() {
        return SendRequestEntity.fromDomain(this);
    }

    public void sendStart() {
        this.sendStartedAt = LocalDateTime.now();
        publishEvent(SendRequestEventCode.SEND_REQUEST_SEND_STARTED);
    }

    public void updateSendResultReport(int totalCount, Map<SendTargetRequestStatusCode, Long> reportMap) {
        long sendCompletedCount = reportMap.getOrDefault(SendTargetRequestStatusCode.COMPLETED, 0L);
        long sendingCount = sendingCount(reportMap);
        long pendingCount = reportMap.getOrDefault(SendTargetRequestStatusCode.PENDING, 0L);
        long creatingCount = reportMap.getOrDefault(SendTargetRequestStatusCode.CREATE, 0L);
        if(sendCompletedCount == totalCount) {
            this.sendEndedAt = LocalDateTime.now();
            return;
        }
    }

    private long sendingCount(Map<SendTargetRequestStatusCode, Long> reportMap) {
        long sendingCount = reportMap.getOrDefault(SendTargetRequestStatusCode.SENDING, 0L);
        long resumeCount = reportMap.getOrDefault(SendTargetRequestStatusCode.RESUME, 0L);
        return sendingCount + resumeCount;
    }

    public void uploadComplete() {
        this.uploadedAt = LocalDateTime.now();
    }


    private void assignPartitionSize(Integer partitionSize) {
        this.partitionSize = partitionSize;
    }

    public void publishEvent(SendRequestEventCode eventCode) {
        SendRequestStatus nextStatus = this.state.handle(eventCode, this);
        this.state = nextStatus.createStatus();
    }

    public void publishEvent(SendRequestEventCode eventCode, String resultMessage) {
        this.resultMessage = resultMessage;
        publishEvent(eventCode);
    }

    public void uploadError(String message) {
        this.uploadedAt = LocalDateTime.now();
        publishEvent(SendRequestEventCode.SEND_REQUEST_UPLOAD_ERROR, message);
    }
}
