package com.ums.orchestration.domain.schedule.policy.cycle;


import com.ums.orchestration.common.code.schedule.CycleCd;
import com.ums.orchestration.common.code.schedule.ScheduleType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleCyclePolicy {
    private ScheduleType scheduleType;
    private CycleCd cycleCd;
    private String cycleValue;
    private SchedulePolicyValue policyValue;

    public static ScheduleCyclePolicy of(SchedulePolicyValue policyValue) {
        return new ScheduleCyclePolicy(policyValue.getScheduleType(),
                policyValue.getCycleCdEnum(),
                policyValue.getCycleValue(),
                policyValue);
    }

    public static ScheduleCyclePolicy realtimeOf() {
        return new ScheduleCyclePolicy(ScheduleType.REALTIME, CycleCd.ALWAYS, null, null);
    }

    public boolean satisfiedCyclePolicy(LocalDateTime requestedAt) {
        if(scheduleType != ScheduleType.RESERVATION) {
            return true;
        }

        LocalTime toRequestAt = requestedAt.toLocalTime();
        LocalTime toReservedAt = LocalTime.parse(cycleValue);

        return toRequestAt.isBefore(toReservedAt);
    }
}