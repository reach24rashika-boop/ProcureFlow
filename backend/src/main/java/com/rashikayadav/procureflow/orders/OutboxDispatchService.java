package com.rashikayadav.procureflow.orders;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
@Service @ConditionalOnProperty(prefix="procureflow.outbox",name="enabled",havingValue="true") public class OutboxDispatchService{
 private final OutboxRepository outbox;private final JavaMailSender mail;private final String from;
 public OutboxDispatchService(OutboxRepository outbox,JavaMailSender mail,@org.springframework.beans.factory.annotation.Value("${procureflow.mail.from:${spring.mail.username:no-reply@procureflow.local}}")String from){this.outbox=outbox;this.mail=mail;this.from=from;}
 @Transactional public void dispatchDue(){for(UUID id:outbox.dueIds(Instant.now(),org.springframework.data.domain.PageRequest.of(0,20)))dispatch(id);}
 @Transactional public void dispatch(UUID id){OutboxEvent event=outbox.findByIdForUpdate(id).orElse(null);if(event==null||event.getState().equals("SENT")||event.getAttempts()>=8||event.getNextAttemptAt().isAfter(Instant.now()))return;
  try{SimpleMailMessage message=new SimpleMailMessage();message.setFrom(from);message.setTo(event.getRecipient());message.setSubject("ProcureFlow purchase order "+event.getPayload().getOrDefault("orderNumber",""));message.setText("A purchase order is ready for your team.\nOrder: "+event.getPayload().getOrDefault("orderNumber","")+"\nPlease sign in to ProcureFlow to view the order details.");mail.send(message);event.sent();}
  catch(MailException ex){int attempt=event.getAttempts()+1;long delay=Math.min(3600,30L*(1L<<Math.min(attempt-1,7)));event.failed("MAIL_DELIVERY_FAILED",Instant.now().plus(Duration.ofSeconds(delay)),attempt>=8);}
 }
}
