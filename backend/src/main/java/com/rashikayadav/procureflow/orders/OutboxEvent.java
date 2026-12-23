package com.rashikayadav.procureflow.orders;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
@Entity @Table(name="notification_outbox")
public class OutboxEvent{
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @Column(name="event_key",nullable=false,unique=true,length=160) private String eventKey;
 @Column(name="event_type",nullable=false,length=40) private String eventType;
 @Column(name="aggregate_id",nullable=false) private UUID aggregateId;
 @Column(nullable=false,length=320) private String recipient;
 @JdbcTypeCode(SqlTypes.JSON) @Column(nullable=false,columnDefinition="jsonb") private Map<String,Object> payload;
 @Column(nullable=false,length=16) private String state="PENDING";
 @Column(nullable=false) private int attempts=0;
 @Column(name="next_attempt_at",nullable=false) private Instant nextAttemptAt=Instant.now();
 @Column(name="last_error_code",length=80) private String lastErrorCode;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt=Instant.now();
 @Column(name="sent_at") private Instant sentAt;
 protected OutboxEvent(){}
 public OutboxEvent(String key,String type,UUID aggregate,String recipient,Map<String,Object> payload){this.eventKey=key;this.eventType=type;this.aggregateId=aggregate;this.recipient=recipient;this.payload=payload;}
 public UUID getId(){return id;} public String getEventKey(){return eventKey;} public String getEventType(){return eventType;} public UUID getAggregateId(){return aggregateId;} public String getRecipient(){return recipient;} public Map<String,Object> getPayload(){return payload;} public String getState(){return state;} public int getAttempts(){return attempts;} public Instant getNextAttemptAt(){return nextAttemptAt;} public String getLastErrorCode(){return lastErrorCode;} public Instant getCreatedAt(){return createdAt;} public Instant getSentAt(){return sentAt;}
 public void failed(String code,Instant next,boolean permanent){attempts++;lastErrorCode=code;nextAttemptAt=next;state=permanent?"FAILED":"PENDING";}
 public void sent(){state="SENT";sentAt=Instant.now();lastErrorCode=null;}
 public void processing(){state="PROCESSING";}
}
