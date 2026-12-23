package com.rashikayadav.procureflow.orders;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
@Configuration @ConditionalOnProperty(prefix="procureflow.outbox",name="enabled",havingValue="true") @EnableScheduling
public class OutboxSchedulerConfiguration{
 @Bean OutboxPoller outboxPoller(OutboxDispatchService dispatch){return new OutboxPoller(dispatch);}
 static class OutboxPoller{
  private final OutboxDispatchService dispatch;OutboxPoller(OutboxDispatchService dispatch){this.dispatch=dispatch;}
  @Scheduled(fixedDelayString="${procureflow.outbox.poll-ms:30000}") public void run(){dispatch.dispatchDue();}
 }
}
