package com.ums.orchestration.domain.target;


import com.ums.orchestration.common.code.target.SendTargetRequestStatusCode;

import java.util.List;

public record SendTargetResultList(
       int totalCount,
       int successCount,
       int failCount,
       int retryCount
) {
    public static SendTargetResultList of(int totalCount, List<SendTargetRequest> updateList) {
        int retryCount = 0;
        int failCount = 0;
        int successCount = 0;

        for (SendTargetRequest target : updateList) {
            SendTargetRequestStatusCode state = target.getState();
            switch (state) {
                case PENDING -> retryCount++;
                case COMPLETED -> {
                    if("SUCCESS".equals(target.getResultCode())) {
                        successCount++;
                    } else {
                        failCount++;
                    }
                }
            }
        }
        return new SendTargetResultList(totalCount, successCount, failCount, retryCount);
    }
}
