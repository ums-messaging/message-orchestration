package com.ums.orchestration.application.schedule;

import com.ums.orchestration.domain.schedule.Schedule;
import com.ums.orchestration.domain.schedule.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ScheduleQueryService {
    private final ScheduleRepository scheduleRepository;

    public Schedule findSchedule(Long scheduleId) {
        return scheduleRepository.findById(scheduleId);
    }
}
