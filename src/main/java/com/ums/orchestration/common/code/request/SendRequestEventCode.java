package com.ums.orchestration.common.code.request;


import com.ums.orchestration.domain.common.status.StatusStateEvent;
import com.ums.orchestration.domain.common.status.StatusFactory;

public enum SendRequestEventCode implements StatusStateEvent {
    SEND_REQUEST_CREATED {
        @Override
        public SendRequestStatus transferToState() {
            return SendRequestStatus.CREATE;
        }
    },
    SEND_UPLOAD_REQUEST_COMPLETE {
        @Override
        public SendRequestStatus transferToState() {
            return SendRequestStatus.READY;
        }
    },
    SEND_REQUEST_UPLOAD_ERROR {
        @Override
        public SendRequestStatus transferToState() {
            return SendRequestStatus.UPLOAD_ERROR;
        }
    },
    SEND_REQUEST_REQUESTED {
        @Override
        public SendRequestStatus transferToState() {
            return SendRequestStatus.REQUEST;
        }
    },
    SEND_REQUEST_CANCELED {
        @Override
        public SendRequestStatus transferToState() {
            return SendRequestStatus.CANCEL;
        }
    },
    SEND_REQUEST_SEND_STARTED {
        @Override
        public SendRequestStatus transferToState() {
            return SendRequestStatus.SENDING;
        }
    },
    SEND_REQUEST_SEND_FAIL {
        @Override
        public SendRequestStatus transferToState() {
            return SendRequestStatus.SEND_ERROR;
        }
    },
    SEND_COMPLETED {
        @Override
        public SendRequestStatus transferToState() {
            return SendRequestStatus.SEND_COMPLETED;
        }
    }
    ;


    @Override
    public SendRequestStatus transferToState() {
        return this.transferToState();
    }

    @Override
    public String eventCode() {
        return this.name();
    }
}
