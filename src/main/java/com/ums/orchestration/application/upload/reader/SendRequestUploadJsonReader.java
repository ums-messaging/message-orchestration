package com.ums.orchestration.application.upload.reader;


import com.ums.orchestration.application.upload.reader.command.SendRequestUploadReadCommand;
import com.ums.orchestration.application.upload.reader.context.SendRequestUploadReadContext;
import com.ums.orchestration.application.upload.reader.model.SendRequestUploadReadRowResult;

public class SendRequestUploadJsonReader implements SendRequestUploadReader {
    @Override
    public SendRequestUploadReadRowResult read(SendRequestUploadReadCommand command, SendRequestUploadReadContext context) {
        return null;
    }
}
