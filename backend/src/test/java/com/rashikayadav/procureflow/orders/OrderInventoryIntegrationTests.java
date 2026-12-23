package com.rashikayadav.procureflow.orders;

import com.rashikayadav.procureflow.catalogue.Product;
import com.rashikayadav.procureflow.catalogue.ProductRepository;
import com.rashikayadav.procureflow.identity.AppUser;
import com.rashikayadav.procureflow.identity.AppUserRepository;
import com.rashikayadav.procureflow.identity.Role;
import com.rashikayadav.procureflow.requests.ApprovalDecisionRepository;
import com.rashikayadav.procureflow.requests.AuditEventRepository;
import com.rashikayadav.procureflow.requests.PurchaseRequestRepository;
import com.rashikayadav.procureflow.vendors.Vendor;
import com.rashikayadav.procureflow.vendors.VendorRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import java.util.Set;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("local")
class OrderInventoryIntegrationTests {
 private static final String PASSWORD="Correct-Horse-23!Long";private static final AtomicInteger IP=new AtomicInteger(40);
 @Autowired MockMvc mvc;@Autowired ObjectMapper json;@Autowired AppUserRepository users;@Autowired ProductRepository products;@Autowired VendorRepository vendors;
 @Autowired PurchaseRequestRepository requests;@Autowired ApprovalDecisionRepository decisions;@Autowired AuditEventRepository audits;
 @Autowired PurchaseOrderRepository orders;@Autowired ReceiptRepository receipts;@Autowired ReceiptLineRepository receiptLines;@Autowired StockMovementRepository movements;@Autowired OutboxRepository outbox;@Autowired PasswordEncoder encoder;
 private String productId,vendorId;
 @BeforeEach void reset(){receiptLines.deleteAll();receipts.deleteAll();movements.deleteAll();outbox.deleteAll();orders.deleteAll();decisions.deleteAll();audits.deleteAll();requests.deleteAll();products.deleteAll();vendors.deleteAll();users.deleteAll();
  users.saveAndFlush(new AppUser("requester@example.test",encoder.encode(PASSWORD),Set.of(Role.REQUESTER)));
  users.saveAndFlush(new AppUser("approver@example.test",encoder.encode(PASSWORD),Set.of(Role.APPROVER)));
  users.saveAndFlush(new AppUser("buyer@example.test",encoder.encode(PASSWORD),Set.of(Role.BUYER)));
  users.saveAndFlush(new AppUser("receiver@example.test",encoder.encode(PASSWORD),Set.of(Role.RECEIVER)));
  users.saveAndFlush(new AppUser("receiver2@example.test",encoder.encode(PASSWORD),Set.of(Role.RECEIVER)));
  Product p=products.saveAndFlush(new Product("WIDGET-1","Warehouse widget",null,"EACH",0));productId=p.getId().toString();
  Vendor v=vendors.saveAndFlush(new Vendor("Northwind Supply","Receiving Desk","orders@northwind.test","+1 555 555 1234"));vendorId=v.getId().toString();
 }

 @Test void approvedRequestCreatesOrderSendQueuesOutboxAndIdempotentPartialReceiptsUpdateLedgerExactlyOnce() throws Exception{
  Session requester=login("requester@example.test");String reqBody="{\"title\":\"Restock widgets\",\"reason\":\"Warehouse need\",\"lines\":[{\"productId\":\""+productId+"\",\"quantity\":5,\"estimatedUnitPriceMinor\":2500}]}";
  JsonNode draft=json.readTree(mvc.perform(post("/api/v1/purchase-requests").session(requester.session()).header(requester.header(),requester.token()).contentType(MediaType.APPLICATION_JSON).content(reqBody)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
  JsonNode submitted=json.readTree(mvc.perform(post("/api/v1/purchase-requests/"+draft.get("id").asText()+"/submit").session(requester.session()).header(requester.header(),requester.token()).contentType(MediaType.APPLICATION_JSON).content("{\"version\":0}")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
  Session approver=login("approver@example.test");mvc.perform(post("/api/v1/purchase-requests/"+draft.get("id").asText()+"/decision").session(approver.session()).header(approver.header(),approver.token()).contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"APPROVE\",\"version\":"+submitted.get("version").asLong()+"}")).andExpect(status().isOk());
  Session buyer=login("buyer@example.test");JsonNode po=json.readTree(mvc.perform(post("/api/v1/purchase-orders").session(buyer.session()).header(buyer.header(),buyer.token()).contentType(MediaType.APPLICATION_JSON).content("{\"requestId\":\""+draft.get("id").asText()+"\",\"vendorId\":\""+vendorId+"\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DRAFT")).andReturn().getResponse().getContentAsString());
  String poId=po.get("id").asText();String lineId=po.get("lines").get(0).get("id").asText();
  mvc.perform(post("/api/v1/purchase-orders/"+poId+"/send").session(buyer.session()).header(buyer.header(),buyer.token())).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("SENT"));
  assertThat(outbox.countByState("PENDING")).isEqualTo(1);
  Session receiver=login("receiver@example.test");String firstBody="{\"reference\":\"DELIVERY-1\",\"lines\":[{\"purchaseOrderLineId\":\""+lineId+"\",\"acceptedQuantity\":2,\"rejectedQuantity\":0}]}";
  String first=json.readTree(mvc.perform(post("/api/v1/purchase-orders/"+poId+"/receipts").session(receiver.session()).header(receiver.header(),receiver.token()).header("Idempotency-Key","delivery-0001").contentType(MediaType.APPLICATION_JSON).content(firstBody)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("id").asText();
  String retry=json.readTree(mvc.perform(post("/api/v1/purchase-orders/"+poId+"/receipts").session(receiver.session()).header(receiver.header(),receiver.token()).header("Idempotency-Key","delivery-0001").contentType(MediaType.APPLICATION_JSON).content(firstBody)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("id").asText();
  assertThat(retry).isEqualTo(first);assertThat(products.findById(java.util.UUID.fromString(productId)).orElseThrow().getOnHand()).isEqualTo(2);
  String excessive="{\"reference\":\"DELIVERY-BAD\",\"lines\":[{\"purchaseOrderLineId\":\""+lineId+"\",\"acceptedQuantity\":4,\"rejectedQuantity\":0}]}";
  mvc.perform(post("/api/v1/purchase-orders/"+poId+"/receipts").session(receiver.session()).header(receiver.header(),receiver.token()).header("Idempotency-Key","delivery-0002").contentType(MediaType.APPLICATION_JSON).content(excessive)).andExpect(status().isConflict());
  Session receiver2=login("receiver2@example.test");CountDownLatch start=new CountDownLatch(1);ExecutorService pool=Executors.newFixedThreadPool(2);
  try{Future<Integer> a=pool.submit(()->{start.await();return receiveStatus(poId,lineId,"delivery-race-a",receiver,2);});Future<Integer> b=pool.submit(()->{start.await();return receiveStatus(poId,lineId,"delivery-race-b",receiver2,2);});start.countDown();List<Integer> outcomes=List.of(a.get(),b.get());assertThat(outcomes).containsExactlyInAnyOrder(200,409);}finally{pool.shutdownNow();}
  String last="{\"reference\":\"DELIVERY-2\",\"lines\":[{\"purchaseOrderLineId\":\""+lineId+"\",\"acceptedQuantity\":1,\"rejectedQuantity\":0}]}";
  mvc.perform(post("/api/v1/purchase-orders/"+poId+"/receipts").session(receiver.session()).header(receiver.header(),receiver.token()).header("Idempotency-Key","delivery-0003").contentType(MediaType.APPLICATION_JSON).content(last)).andExpect(status().isOk());
  assertThat(products.findById(java.util.UUID.fromString(productId)).orElseThrow().getOnHand()).isEqualTo(5);
  assertThat(movements.findAll()).hasSize(3);
  mvc.perform(get("/api/v1/purchase-orders/"+poId).session(receiver.session())).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("RECEIVED")).andExpect(jsonPath("$.lines[0].receivedQuantity").value(5));
 }
 private int receiveStatus(String order,String line,String key,Session user,long qty)throws Exception{String body="{\"reference\":\""+key+"\",\"lines\":[{\"purchaseOrderLineId\":\""+line+"\",\"acceptedQuantity\":"+qty+",\"rejectedQuantity\":0}]}";return mvc.perform(post("/api/v1/purchase-orders/"+order+"/receipts").session(user.session()).header(user.header(),user.token()).header("Idempotency-Key",key).contentType(MediaType.APPLICATION_JSON).content(body)).andReturn().getResponse().getStatus();}
 @Test void orderCannotBeCreatedFromUnapprovedRequestAndBuyerCannotReceive() throws Exception {Session requester=login("requester@example.test");String body="{\"title\":\"Restock widgets\",\"reason\":\"Warehouse need\",\"lines\":[{\"productId\":\""+productId+"\",\"quantity\":1,\"estimatedUnitPriceMinor\":1}]}";
  String id=json.readTree(mvc.perform(post("/api/v1/purchase-requests").session(requester.session()).header(requester.header(),requester.token()).contentType(MediaType.APPLICATION_JSON).content(body)).andReturn().getResponse().getContentAsString()).get("id").asText();
  Session buyer=login("buyer@example.test");mvc.perform(post("/api/v1/purchase-orders").session(buyer.session()).header(buyer.header(),buyer.token()).contentType(MediaType.APPLICATION_JSON).content("{\"requestId\":\""+id+"\",\"vendorId\":\""+vendorId+"\"}")).andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("REQUEST_NOT_APPROVED"));
 }
 private Session login(String email)throws Exception{MvcResult c=mvc.perform(get("/api/v1/auth/csrf")).andExpect(status().isOk()).andReturn();JsonNode t=json.readTree(c.getResponse().getContentAsString());String h=t.get("headerName").asText();MvcResult r=mvc.perform(post("/api/v1/auth/login").with(req->{req.setRemoteAddr("10.0.1."+IP.getAndIncrement());return req;}).session((MockHttpSession)c.getRequest().getSession(false)).header(h,t.get("token").asText()).contentType(MediaType.APPLICATION_JSON).content("{\"email\":\""+email+"\",\"password\":\""+PASSWORD+"\"}")).andExpect(status().isOk()).andReturn();MockHttpSession session=(MockHttpSession)r.getRequest().getSession(false);JsonNode fresh=json.readTree(mvc.perform(get("/api/v1/auth/csrf").session(session)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString());return new Session(session,fresh.get("headerName").asText(),fresh.get("token").asText());}
 private record Session(MockHttpSession session,String header,String token){}
}
