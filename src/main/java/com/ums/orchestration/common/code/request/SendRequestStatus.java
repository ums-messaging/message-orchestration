package com.ums.orchestration.common.code.request;

import com.ums.orchestration.domain.common.status.StatusFactory;
import com.ums.orchestration.domain.request.state.*;

public enum SendRequestStatus implements StatusFactory {
    CREATE {
        @Override
        public SendRequestState createStatus() {
            return new SendRequestCreateState();
        }
    },
    REQUEST {
        @Override
        public SendRequestState createStatus() {
            return new SendRequestRequestState();
        }
    },
    READY {
        @Override
        public SendRequestState createStatus() {
            return new SendRequestReadyState();
        }
    },
    CANCEL{
        @Override
        public SendRequestState createStatus() {
            return new SendRequestCancelState();
        }
    },
    SENDING {
        @Override
        public SendRequestState createStatus() {
            return new SendRequestSendingState();
        }
    },
    UPLOAD_ERROR {
        @Override
        public SendRequestState createStatus() {
            return new SendRequestUploadErrorState();
        }
    },
    SEND_COMPLETED {
        @Override
        public SendRequestState createStatus() {
            return new SendRequestCompleteState();
        }
    },
    PAUSE{
        @Override
        public SendRequestState createStatus() {
            return new SendRequestPauseState();
        }
    },
    SEND_ERROR {
        @Override
        public SendRequestState createStatus() {
            return new SendRequestFailState();
        }
    };


    @Override
    public SendRequestState createStatus() {
        return createStatus();
    }
}