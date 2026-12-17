package com.ums.orchestration.domain.target;

import java.util.List;

public interface SendTargetErrorRepository {
    void saveAll(List<SendTargetError> errorList);
}
