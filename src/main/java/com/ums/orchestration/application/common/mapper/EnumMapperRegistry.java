package com.ums.orchestration.application.common.mapper;

import com.ums.orchestration.common.code.request.CommonCode;
import com.ums.orchestration.common.code.request.SendRequestCode;
import com.ums.orchestration.common.code.schedule.ScheduleCode;
import com.ums.orchestration.common.code.upload.SendRequestUploadCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class EnumMapperRegistry {
    @Autowired
    public EnumMapperRegistry(EnumMapperFactory factory) {
        factory.register(CommonCode.class);
        factory.register(SendRequestCode.class);
        factory.register(ScheduleCode.class);
        factory.register(SendRequestUploadCode.class);
    }
}
