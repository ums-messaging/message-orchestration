package com.ums.orchestration.domain.target;


import com.ums.orchestration.adaptor.in.queue.paylod.SendRequestUploadPayload;
import com.ums.orchestration.adaptor.in.queue.paylod.SendTargetRowPayload;
import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendTargetRequestEntity;
import com.ums.orchestration.adaptor.out.queue.payload.SendTargetRequestPayload;
import com.ums.orchestration.application.target.command.SendTargetResultCommand;
import com.ums.orchestration.application.upload.reader.model.SendRequestUploadReadRow;
import com.ums.orchestration.common.code.target.SendTargetRequestStatusCode;
import com.ums.orchestration.common.util.JsonUtil;
import com.ums.orchestration.domain.target.group.DomainGroup;
import com.ums.orchestration.domain.target.receiver.Receiver;
import com.ums.orchestration.domain.target.state.*;
import com.ums.orchestration.domain.upload.SendRequestUploadReport;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@ToString
public class SendTargetRequest {
    private Long id;
    private DomainGroup group;
    private Receiver receiver;
    private SendTargetRequestStatusCode state;
    private int retryCount;
    private String resultCode;
    private String resultMessage;
    private Map<String, Object> messageVariable = new HashMap<>();
    private LocalDateTime createdAt;
    private LocalDateTime sendStartAt;
    private LocalDateTime sendEndAt;

    public static SendTargetRequest of(DomainGroup group, SendTargetRowPayload row) {
        SendTargetRequest targetRequest = new SendTargetRequest();
        targetRequest.assignDomainGroup(group);
        targetRequest.assignReceiver(row.messageVariable());
        targetRequest.assignTargetRequestState(new SendTargetCreateState());
        targetRequest.assignMessageVariable(row.rowNo(), row.messageVariable());
        return targetRequest;
    }

    public static SendTargetRequest of(Long sendRequestId, SendTargetRowPayload payload) {
        SendTargetRequest targetRequest = new SendTargetRequest();
        targetRequest.assignDomainGroup(new DomainGroup(sendRequestId, null, payload.groupKey()));
        targetRequest.assignReceiver(payload.messageVariable());
        targetRequest.assignTargetRequestState(new SendTargetCreateState());
        targetRequest.assignMessageVariable(payload.rowNo(), payload.messageVariable());
        return targetRequest;
    }
    private void assignReceiver(Map<String, Object> targetData) {
        this.receiver = Receiver.of(targetData);
    }

    private void assignDomainGroup(DomainGroup group) {
        this.group = group;
    }

    public static SendTargetRequest failureOf(Long sendRequestId, int rowNo, Map<String, Object> targetData, String errorMessage) {
        SendTargetRequest targetRequest = new SendTargetRequest();
        DomainGroup group = DomainGroup.of(sendRequestId, 0L, "null");
        targetRequest.assignDomainGroup(group);
        targetRequest.assignReceiver(targetData);
        targetRequest.assignTargetRequestState(new SendTargetErrorState(), errorMessage);
        targetRequest.assignMessageVariable(rowNo, targetData);

        return targetRequest;
    }
    private void assignTargetRequestState(SendTargetRequestState state) {
        this.state = state.currentStateCode();
    }
    private void assignTargetRequestState(SendTargetRequestState state, String errorMessage) {
        this.state = state.currentStateCode();
        this.resultMessage = errorMessage;
    }

    private void assignMessageVariable(int rowNo, Map<String, Object> targetData) {
        this.messageVariable = generateMessageVariables(rowNo, targetData);
    }

    private Map<String, Object> generateMessageVariables(int rowNo, Map<String, Object> targetData) {
        Map<String, Object> messageVariable = new HashMap<>();
        messageVariable.put("row_no", rowNo);
        messageVariable.putAll(targetData);
        return messageVariable;
    }

    public String toMessageVariable() {
        String json = JsonUtil.toJson(this.messageVariable);
        if (!StringUtils.hasText(json)) {
            return this.messageVariable.toString();
        }
        return json;
    }

    public Integer getRow() {
        return Optional.ofNullable(this.messageVariable.get("row_no"))
                .map(String::valueOf)
                .map(Integer::parseInt)
                .orElse(-1);
    }

    public SendTargetRequestEntity toEntity() {
        return SendTargetRequestEntity.fromDomain(this);
    }

    public static SendTargetRequest fromEntity(Long sendRequestId, SendTargetRequestEntity entity) {
        SendTargetRequest request = new SendTargetRequest(sendRequestId, entity);
        return request;
    }
    private SendTargetRequest(Long sendRequestId, SendTargetRequestEntity entity) {
        this.id = entity.getId();
        this.group = new DomainGroup(sendRequestId, entity.getGroupId(), entity.getGroupKey());
        this.state = SendTargetRequestStatusCode.valueOf(entity.getStatus());
        this.receiver = new Receiver(entity.getTargetKey(), entity.getTargetName(), entity.getContact());
        this.messageVariable = JsonUtil.toMap(entity.getMessageVariable(), Object.class);
        this.createdAt = entity.getCreatedAt();
    }

    public void updateGroupAndStatus(DomainGroup newGroup) {
        this.state = new SendTargetSendingState().currentStateCode();
        this.group = newGroup;
    }

    public void updateStatusAndSendResult(SendTargetResultCommand command) {
        this.state = command.status();
        if("RETRY".equals(command.resultCode())) {
            this.state = SendTargetRequestStatusCode.PENDING;
            this.retryCount++;
        }
        this.resultCode = command.resultCode();
        this.resultMessage = command.resultMessage();
    }
}
