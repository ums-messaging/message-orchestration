package com.ums.orchestration.domain.target;

import com.ums.orchestration.adaptor.in.queue.paylod.SendTargetRowPayload;
import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendTargetErrorEntity;
import com.ums.orchestration.common.code.target.SendTargetErrorTypeCode;
import com.ums.orchestration.common.util.JsonUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Optional;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SendTargetError {
    private Long id;
    private Long targetId;
    private Long sendRequestId;
    private SendTargetErrorTypeCode errorType;
    private String errorMessage;
    private Long groupId;
    private String payload;
    private LocalDateTime createdAt;

    private SendTargetError(Long sendRequestId, SendTargetErrorTypeCode errorType, SendTargetRowPayload payload) {
        this.sendRequestId = sendRequestId;
        this.errorType = errorType;
        this.errorMessage = payload.resultMessage();
        this.payload = JsonUtil.toJson(payload.messageVariable());
    }

    public static SendTargetError of(SendTargetRequest target, SendTargetErrorTypeCode errorType, String errorMessage) {
        SendTargetError error = new SendTargetError(target);
        error.assignTargetId(target.getId(), String.valueOf(target.getMessageVariable().get("row_no")));
        error.assignErrorData(errorType, errorMessage);
        return error;
    }
    public static SendTargetError of(Long sendRequestId,SendTargetErrorTypeCode errorType, SendTargetRowPayload payload) {
        SendTargetError error = new SendTargetError(sendRequestId, errorType, payload);
        return error;
    }

    public static SendTargetError of(SendTargetRequest target, SendTargetErrorTypeCode errorType) {
        SendTargetError error = new SendTargetError(target);
        error.assignErrorData(errorType, target.getResultMessage());
        return error;
    }

    private void assignTargetId(Long targetId, String rowNo) {
        Long no = Optional.ofNullable(rowNo)
                .map(Long::parseLong)
                .orElse(0L);
        this.targetId = Optional.ofNullable(targetId)
                .orElse(no);

    }

    private void assignErrorData(SendTargetErrorTypeCode errorType, String errorMessage) {
        this.errorType = errorType;
        this.errorMessage = errorMessage;
    }
    private SendTargetError(SendTargetRequest target) {
        this.sendRequestId = target.getGroup().sendRequestId();
        this.groupId = Optional.ofNullable(target.getGroup().groupId())
                .orElse(0L);
        this.payload = target.getMessageVariable().toString();
        this.createdAt = LocalDateTime.now();
    }
    public SendTargetErrorEntity toEntity() {
        return SendTargetErrorEntity.fromDomain(this);
    }
}
