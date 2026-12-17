package com.ums.orchestration.adaptor.out.persistance.jpa.repository;


import com.ums.orchestration.adaptor.out.persistance.querydsl.SendRequestWithScheduleDto;
import com.ums.orchestration.adaptor.out.persistance.querydsl.SendRequestWithUploadQueryDto;

public interface SendRequestQueryRepository {
    SendRequestWithUploadQueryDto findWithSendRequestUploadById(Long sendRequestId);
    SendRequestWithScheduleDto findWithScheduleById(Long id);
}
