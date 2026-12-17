package com.ums.orchestration.adaptor.out.persistance.jdbc;

import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendTargetErrorEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class SendTargetErrorJdbcTemplate {
    private final JdbcTemplate jdbcTemplate;

    public List<SendTargetErrorEntity> saveAll(List<SendTargetErrorEntity> errorList) {
        String sql = """
                insert into send_target_error () values ();
                """;
        jdbcTemplate.batchUpdate(sql

                );
        return errorList;
    }
}
