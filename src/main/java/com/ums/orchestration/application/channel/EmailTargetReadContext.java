package com.ums.orchestration.application.channel;

import com.ums.orchestration.adaptor.in.queue.paylod.SendTargetRowPayload;
import com.ums.orchestration.adaptor.out.api.message.request.ChannelSendRequest;
import com.ums.orchestration.application.common.exception.SendTargetRequestException;
import com.ums.orchestration.application.common.exception.code.SendTargetRequestErrorCode;
import com.ums.orchestration.application.upload.reader.model.SendRequestUploadReadRow;
import com.ums.orchestration.application.upload.reader.context.SendRequestUploadReadContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;



@Slf4j
public class EmailTargetReadContext extends SendRequestUploadReadContext {

    public EmailTargetReadContext(ChannelSendRequest request,
                                  EmailResponseBody body) {
        super(request, body.groupKey(), body.partitionSize());
    }

    @Override
    public SendTargetRowPayload createPayload(SendRequestUploadReadRow row, String groupKey) {
        String email = (String) row.getMessageVariable().get("email");
        if(StringUtils.hasText(email)) {
            String[] array = email.split(groupKey);
            if(array.length >= 2) {
                return SendTargetRowPayload.of(array[1], email, row);
            }
        }
        throw SendTargetRequestException.of(SendTargetRequestErrorCode.INVALID_CONTACT, row.rowNo());
    }
}