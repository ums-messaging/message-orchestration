package com.ums.orchestration.application.upload.reader;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelReader;
import com.ums.orchestration.adaptor.in.queue.paylod.SendTargetRowPayload;
import com.ums.orchestration.adaptor.out.storage.AwsS3Repository;
import com.ums.orchestration.application.upload.reader.command.SendRequestUploadReadCommand;
import com.ums.orchestration.application.upload.reader.listener.SendRequestFileReadListener;
import com.ums.orchestration.application.upload.reader.context.SendRequestUploadReadContext;
import com.ums.orchestration.application.upload.reader.model.SendRequestUploadReadRowResult;
import com.ums.orchestration.application.target.uploader.SendTargetRequestUploader;
import com.ums.orchestration.common.code.upload.SendRequestUploadResultCode;
import com.ums.orchestration.domain.target.SendTargetRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.util.TempFile;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;


@Slf4j
@Component
@RequiredArgsConstructor
public class SendRequestUploadFileReader implements SendRequestUploadReader {
    private final SendTargetRequestUploader worker;
    private final AwsS3Repository repository;

    public SendRequestUploadReadRowResult read(SendRequestUploadReadCommand command, SendRequestUploadReadContext context) {
        Consumer<List<SendTargetRowPayload>> uploader = worker.getSendTargetRequestUploader(command);
        try (InputStream is = repository.getFileContent(command.objectKey())){
            long startMs = System.currentTimeMillis();
            SendRequestFileReadListener listener = new SendRequestFileReadListener(command, context, uploader);

            EasyExcel.read(is, listener)
                    .sheet()
                    .doRead();

//            log.info("파일 처리 시간 = {}", System.currentTimeMillis() - startMs);
            long endMs = System.currentTimeMillis();
            log.info("[{}] 엑셀 파일 처리 시간 : {} ",command.customerKey(), endMs - startMs);
            return SendRequestUploadReadRowResult.of(context);
        } catch (Exception e) {
            String errorMessage = e.getMessage();
            return SendRequestUploadReadRowResult.of(context, SendRequestUploadResultCode.UPLOAD_FAIL, errorMessage);
        }
    }
}
