package com.ums.orchestration.adaptor.in.queue.paylod;


import com.ums.orchestration.application.upload.reader.model.SendRequestUploadReadRow;
import com.ums.orchestration.domain.target.group.DomainGroup;

import java.util.Map;

public record SendTargetRowPayload(
    int rowNo,
    String groupKey,
    boolean isSuccess,
    String resultMessage,
    String targetKey,
    String targetName,
    String contact,
    Map<String, Object> messageVariable
    ) {

    public static SendTargetRowPayload of(String groupKey, String contact, SendRequestUploadReadRow r) {
        return new SendTargetRowPayload(
                r.rowNo(),
                groupKey,
                true,
                null,
                r.readValue("key"),
                r.readValue("name"),
                contact,
                r.getMessageVariable()
        );
    }

    public static SendTargetRowPayload of(int rowNo, Map<String, Object> targetData, String errorMessage) {
        return new SendTargetRowPayload(
                rowNo,
                null,
                false,
                errorMessage,
                null,
                null,
                null,
                targetData
        );
    }
}
