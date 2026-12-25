package com.ums.orchestration.application.target.result;


import com.ums.orchestration.common.code.target.SendTargetErrorTypeCode;
import com.ums.orchestration.domain.target.SendTargetError;
import com.ums.orchestration.domain.target.SendTargetRequest;

import java.util.List;

public record SendTargetUploadResult(
        String uploadStatus,
        String messages,
        List<SendTargetRequest> successList,
        List<SendTargetError> errorList
) {
    public static SendTargetUploadResult successOf(String customerKey,List<SendTargetRequest> targetList) {
        return new SendTargetUploadResult(
                "SUCCESS",
                null,
                targetList, List.of());
    }

    public static SendTargetUploadResult failOf(List<SendTargetRequest> targetList, String errorMessage) {
        List<SendTargetError> errorList = targetList.stream()
                .map(target -> SendTargetError.of(target, SendTargetErrorTypeCode.UPLOAD_ERROR, errorMessage))
                .toList();
        return new SendTargetUploadResult("FAIL", errorMessage, targetList, errorList);
    }

    public Integer totalCount() {
        return successList.size() + errorList.size();
    }

    public Integer successCount() {
        return successList.size();
    }

    public Integer failCount() {
        return errorList.size();
    }
}
