package com.ums.orchestration.domain.common.status;


public interface StatusStateEvent  {
    StatusFactory transferToState();
    String eventCode();
}
