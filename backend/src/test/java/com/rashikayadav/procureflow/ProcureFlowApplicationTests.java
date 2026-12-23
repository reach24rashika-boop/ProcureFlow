package com.rashikayadav.procureflow;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ProcureFlowApplicationTests {
    @Autowired private JdbcTemplate jdbc;

    @Test
    void applicationContextStartsAndFlywayCreatesPhaseFourSchema() {
        assertThat(jdbc.queryForObject("select version from flyway_schema_history where success = true order by installed_rank desc limit 1", String.class)).isEqualTo("4");
        assertThat(jdbc.queryForObject("select count(*) from information_schema.tables where table_schema = 'public' and table_name in ('app_users','products','vendors','purchase_requests','purchase_request_lines','approval_decisions','audit_events','purchase_orders','purchase_order_lines','receipts','receipt_lines','stock_movements','notification_outbox')", Integer.class)).isEqualTo(13);
    }
}
