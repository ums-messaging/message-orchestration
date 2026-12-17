package com.ums.orchestration.domain.schedule.policy.cycle;

import com.ums.orchestration.common.code.schedule.CycleCd;
import com.ums.orchestration.common.code.schedule.ScheduleType;
import com.ums.orchestration.domain.common.exception.ScheduleDomainException;
import com.ums.orchestration.domain.common.exception.code.ScheduleErrorCode;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;


public class ReservationPolicyValue implements SchedulePolicyValue {
    private LocalDateTime reservationDt;

    public static ReservationPolicyValue of(String cycleValue) {
        try {
            // 현재 시간으로 부터 60분 기준 이전일 수 없다.
            LocalDateTime reservationDate = LocalDateTime.parse(cycleValue, DateTimeFormatter.ofPattern("yyyyMMdd HH:mm:ss"))
                    .withSecond(0)
                    .withNano(0);
            LocalDateTime compareDate = LocalDateTime.now().plusHours(1).withSecond(0).withNano(0);
            if(reservationDate.isBefore(compareDate)) {
                throw ScheduleDomainException.of(ScheduleErrorCode.INVALID_RESERVATION_DATE);
            }
            return new ReservationPolicyValue(reservationDate);
        } catch (DateTimeParseException e) {
            throw e;
        }
    }

    private ReservationPolicyValue (LocalDateTime reservationDt) {
        this.reservationDt = reservationDt;
    }

    @Override
    public ScheduleType getScheduleType() {
        return ScheduleType.RESERVATION;
    }

    @Override
    public CycleCd getCycleCdEnum() {
        return CycleCd.ONCE;
    }

    @Override
    public String getCycleValue() {
        return reservationDt.format(DateTimeFormatter.ofPattern("yyyyMMdd HH:mm:ss"));
    }
}
