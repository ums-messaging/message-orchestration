package com.ums.orchestration.adaptor.out.api.message.result;

import com.ums.orchestration.application.upload.reader.context.SendRequestUploadReadContext;
import com.ums.orchestration.domain.request.SendRequest;

public record ChannelMessageResult(

) {
    public static ChannelMessageResult of(SendRequestUploadReadContext context) {
        return null;
    }
}
