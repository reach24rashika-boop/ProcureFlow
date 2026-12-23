package com.rashikayadav.procureflow.orders;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
class OutboxDispatchTests{
 @Test void emailFailureSchedulesRetryAndDoesNotThrowIntoOrderFlow(){OutboxRepository repo=mock(OutboxRepository.class);JavaMailSender mail=mock(JavaMailSender.class);UUID id=UUID.randomUUID();OutboxEvent event=new OutboxEvent("PO_SENT:1","PURCHASE_ORDER_SENT",UUID.randomUUID(),"vendor@example.test",Map.of("orderNumber","PO-1"));when(repo.findByIdForUpdate(id)).thenReturn(Optional.of(event));doThrow(new MailSendException("offline")).when(mail).send(any(org.springframework.mail.SimpleMailMessage.class));new OutboxDispatchService(repo,mail,"noreply@example.test").dispatch(id);assertThat(event.getState()).isEqualTo("PENDING");assertThat(event.getAttempts()).isEqualTo(1);assertThat(event.getLastErrorCode()).isEqualTo("MAIL_DELIVERY_FAILED");assertThat(event.getNextAttemptAt()).isAfter(Instant.now());}
 @Test void successfulEmailMarksEventSent(){OutboxRepository repo=mock(OutboxRepository.class);JavaMailSender mail=mock(JavaMailSender.class);UUID id=UUID.randomUUID();OutboxEvent event=new OutboxEvent("PO_SENT:1","PURCHASE_ORDER_SENT",UUID.randomUUID(),"vendor@example.test",Map.of("orderNumber","PO-1"));when(repo.findByIdForUpdate(id)).thenReturn(Optional.of(event));new OutboxDispatchService(repo,mail,"noreply@example.test").dispatch(id);assertThat(event.getState()).isEqualTo("SENT");assertThat(event.getSentAt()).isNotNull();verify(mail).send(any(org.springframework.mail.SimpleMailMessage.class));}
}
