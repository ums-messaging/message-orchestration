package com.ums.orchestration.adaptor.out.persistance.jdbc;


import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendTargetRequestEntity;
import com.ums.orchestration.domain.target.SendTargetRequest;
import com.ums.orchestration.domain.target.group.DomainGroup;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Repository
@RequiredArgsConstructor
public class SendTargetRequestJdbcTemplate {
    private final JdbcTemplate jdbcTemplate;

    public Map<Long, DomainGroup> updateSetGroupIdAndStatus(Long groupId, List<SendTargetRequest> targetList) {
        String sql = """
                    UPDATE send_target_request
                    SET group_id = ? , status = ?
                    WHERE id = ? AND send_request_id = ? AND group_key = ?
                """;

        jdbcTemplate.batchUpdate(
                    sql,
                    targetList,
                    targetList.size(),
                    (ps, target) -> {
                        int idx = 1;
                        ps.setLong(idx++, groupId);
                        ps.setString(idx++, target.getState().name());
                        ps.setLong(idx++, target.getId());
                        ps.setLong(idx++, target.getGroup().sendRequestId());
                        ps.setString(idx++, target.getGroup().groupKey());
                    }
                );
        return targetList.stream()
                .map(SendTargetRequest::getGroup)
                .collect(Collectors.toMap(v -> v.groupId(),
                        Function.identity(),
                        (oldVal, newVal) -> newVal
                ));
    }

    public List<SendTargetRequestEntity> insertSendTargetList(Long sendRequestId,
                                                              List<SendTargetRequestEntity> targetList) {
        String sql = """
                    insert into send_target_request(
                        id,
                        target_key,
                        target_name,
                        contact,
                        status,
                        group_key,
                        message_variable,
                        send_request_id,
                        created_at
                    ) 
                    values(
                        ?, ?, ?, ?, ?, ?, ?, ?, ?
                    )
                """;
        jdbcTemplate.batchUpdate(
                sql,
                targetList,
                targetList.size(),
                (ps, target) -> {
                    int idx = 1;
                    ps.setLong(idx++, target.getId());
                    ps.setString(idx++, target.getTargetKey());
                    ps.setString(idx++, target.getTargetName());
                    ps.setString(idx++, target.getContact());
                    ps.setString(idx++, target.getStatus());
                    ps.setString(idx++, target.getGroupKey());
                    ps.setString(idx++, target.getMessageVariable());
                    ps.setLong(idx++, sendRequestId);
                    ps.setTimestamp(idx++, Timestamp.valueOf(LocalDateTime.now()));
                }
        );
        return targetList;
    }

    public int updateSendTargetResult(Long sendRequestId, List<SendTargetRequest> targetList) {
        String sql = """
                    update send_target_request
                    set status = ?, 
                        retry_count = ?,
                        result_code = ?,
                        result_message = ?
                    where send_request_id = ? and contact = ?  
                """;
        jdbcTemplate.batchUpdate(sql, targetList, targetList.size(),
                (ps, target) -> {
                    int i = 1;
                    ps.setString(i++, target.getState().code());
                    ps.setInt(i++, target.getRetryCount());
                    ps.setString(i++, target.getResultCode());
                    ps.setString(i++, target.getResultMessage());
                    ps.setLong(i++, sendRequestId);
                    ps.setString(i++, target.getReceiver().getContact());
                });
        return 0;
    }
}
