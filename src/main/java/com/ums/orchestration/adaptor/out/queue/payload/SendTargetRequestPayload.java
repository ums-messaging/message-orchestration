package com.ums.orchestration.adaptor.out.queue.payload;

import com.ums.orchestration.domain.target.SendTargetRequest;

import java.util.Map;

public record SendTargetRequestPayload(
        Long id,
        Long groupId,
        String groupKey,
        String targetKey,
        String name,
        String contact,
        Map<String, Object> messageVariable
) {
    public static SendTargetRequestPayload of(SendTargetRequest target) {
        return new SendTargetRequestPayload(
                target.getId(),
                target.getGroup().groupId(),
                target.getGroup().groupKey(),
                target.getReceiver().getTargetKey(),
                target.getReceiver().getName(),
                target.getReceiver().getContact(),
                target.getMessageVariable()
        );
    }
}
