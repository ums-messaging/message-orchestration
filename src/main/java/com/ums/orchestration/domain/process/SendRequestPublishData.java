package com.ums.orchestration.domain.process;

import com.ums.orchestration.adaptor.out.queue.payload.SendGroupRequestPayload;
import com.ums.orchestration.common.util.JsonUtil;

public record SendRequestPublishData(
        String publishType,
        String topic,
        String processKey,
        String payload
) {
    public static SendRequestPublishData of(String topic, String processKey, SendGroupRequestPayload payload) {
        return new SendRequestPublishData(
                "KAFKA",
                topic,
                processKey,
                JsonUtil.toJson(payload)
        );
    }
    public static SendRequestPublishData of(String topic, String processKey, String payload) {
        return new SendRequestPublishData(
                "KAFKA",
                topic,
                processKey,
                payload
        );
    }
}
