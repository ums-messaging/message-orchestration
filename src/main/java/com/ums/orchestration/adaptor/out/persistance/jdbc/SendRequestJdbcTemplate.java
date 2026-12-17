package com.ums.orchestration.adaptor.out.persistance.jdbc;

import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendRequestEntity;
import com.ums.orchestration.domain.request.SendRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@Slf4j
@Repository
@RequiredArgsConstructor
public class SendRequestJdbcTemplate {
    private final JdbcTemplate jdbcTemplate;

    public int save(SendRequestEntity sendRequest, Long scheduleId, Long uploadId) {
        String sql = """
                    insert into SEND_REQUEST (
                                     id,
                                     channel_type,
                                     retry_count,
                                     status,
                                     customer_id,
                                     customer_key,
                                     schedule_id,
                                     upload_id,
                                     group_count,
                                     partition_size,
                                     created_at
                                )
                    values (?, ?, ?, ?, ?, ?, ? , ?, ? , ?, ?)
                """;
        long start = System.nanoTime();

        int result = jdbcTemplate.update(sql,
                sendRequest.getId(),
                sendRequest.getChannelType(),
                sendRequest.getRetryCount(),
                sendRequest.getStatus(),
                sendRequest.getCustomerId(),
                sendRequest.getCustomerKey(),
                scheduleId,
                uploadId,
                sendRequest.getGroupCount(),
                sendRequest.getPartitionSize(),
                Timestamp.valueOf(LocalDateTime.now())
        );

        long insertEnd = System.nanoTime();
//
//        log.info("INSERT: {}ms",
//                (insertEnd - start) / 1_000_000);
        return result;
    }

    public int updateStatus(SendRequest sendRequest) {
        String sql = """
                    UPDATE SEND_REQUEST
                    SET status = ?, result_message = ?
                    WHERE id = ?
                """;

        return jdbcTemplate.update(sql,
                sendRequest.getState().currentStatus().name(),
                sendRequest.getResultMessage(),
                sendRequest.getId()
                );
    }
}
