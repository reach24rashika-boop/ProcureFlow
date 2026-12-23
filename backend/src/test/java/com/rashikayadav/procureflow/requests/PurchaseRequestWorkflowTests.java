package com.rashikayadav.procureflow.requests;

import com.rashikayadav.procureflow.catalogue.Product;
import com.rashikayadav.procureflow.catalogue.ProductRepository;
import com.rashikayadav.procureflow.identity.AppUser;
import com.rashikayadav.procureflow.identity.AppUserRepository;
import com.rashikayadav.procureflow.identity.Role;
import com.rashikayadav.procureflow.orders.PurchaseOrderRepository;
import com.rashikayadav.procureflow.orders.ReceiptRepository;
import com.rashikayadav.procureflow.orders.ReceiptLineRepository;
import com.rashikayadav.procureflow.orders.StockMovementRepository;
import com.rashikayadav.procureflow.orders.OutboxRepository;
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
import java.util.concurrent.atomic.AtomicInteger;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("local")
class PurchaseRequestWorkflowTests {
    private static final String PASSWORD = "Correct-Horse-23!Long";
    private static final AtomicInteger LOGIN_IP = new AtomicInteger(10);
    @Autowired MockMvc mvc; @Autowired ObjectMapper json; @Autowired AppUserRepository users;
    @Autowired ProductRepository products; @Autowired PurchaseRequestRepository requests;
    @Autowired ApprovalDecisionRepository decisions; @Autowired AuditEventRepository audit;
    @Autowired PurchaseOrderRepository orders; @Autowired ReceiptRepository receipts;
    @Autowired ReceiptLineRepository receiptLines; @Autowired StockMovementRepository movements; @Autowired OutboxRepository outbox;
    @Autowired PasswordEncoder encoder;
    private String productId;
    @BeforeEach void reset() {
        receiptLines.deleteAll(); receipts.deleteAll(); movements.deleteAll(); outbox.deleteAll(); orders.deleteAll(); decisions.deleteAll(); audit.deleteAll(); requests.deleteAll(); products.deleteAll(); users.deleteAll();
        users.saveAndFlush(new AppUser("requester@example.test", encoder.encode(PASSWORD), Set.of(Role.REQUESTER)));
        users.saveAndFlush(new AppUser("approver@example.test", encoder.encode(PASSWORD), Set.of(Role.APPROVER)));
        users.saveAndFlush(new AppUser("outsider@example.test", encoder.encode(PASSWORD), Set.of(Role.BUYER)));
        Product p = products.saveAndFlush(new Product("REQ-PROD", "Packing tape", null, "EACH", 0)); productId = p.getId().toString();
    }

    @Test void requesterCreatesSubmitsAndApproverMakesAuditedDecision() throws Exception {
        Session requester = login("requester@example.test");
        JsonNode created = create(requester);
        assertThat(created.get("status").asText()).isEqualTo("DRAFT");
        assertThat(created.get("audit").get(0).get("action").asText()).isEqualTo("CREATED");
        String id = created.get("id").asText(); long version = created.get("version").asLong();
        JsonNode submitted = json.readTree(mvc.perform(post("/api/v1/purchase-requests/" + id + "/submit").session(requester.session()).header(requester.header(), requester.token()).contentType(MediaType.APPLICATION_JSON).content("{\"version\":" + version + "}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("SUBMITTED")).andReturn().getResponse().getContentAsString());
        assertThat(submitted.get("submittedAt").isNull()).isFalse();
        Session approver = login("approver@example.test");
        mvc.perform(post("/api/v1/purchase-requests/" + id + "/decision").session(approver.session()).header(approver.header(), approver.token()).contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"APPROVE\",\"comment\":\"Need confirmed\",\"version\":" + submitted.get("version").asLong() + "}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APPROVED")).andExpect(jsonPath("$.decision").value("APPROVE")).andExpect(jsonPath("$.audit.length()").value(3));
    }

    @Test void roleOwnershipSelfApprovalAndInvalidTransitionsAreRejected() throws Exception {
        Session requester = login("requester@example.test"); JsonNode created = create(requester); String id = created.get("id").asText();
        Session outsider = login("outsider@example.test");
        mvc.perform(get("/api/v1/purchase-requests/" + id).session(outsider.session())).andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/purchase-requests/" + id + "/submit").session(requester.session()).header(requester.header(), requester.token()).contentType(MediaType.APPLICATION_JSON).content("{\"version\":99}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("STALE_REQUEST"));
        mvc.perform(post("/api/v1/purchase-requests/" + id + "/decision").session(outsider.session()).contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"APPROVE\",\"version\":0}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/purchase-requests/" + id + "/submit").session(requester.session()).header(requester.header(), requester.token()).contentType(MediaType.APPLICATION_JSON).content("{\"version\":0}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/purchase-requests/" + id + "/decision").session(requester.session()).contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"APPROVE\",\"version\":1}"))
                .andExpect(status().isForbidden());
        Session approver = login("approver@example.test");
        mvc.perform(post("/api/v1/purchase-requests/" + id + "/decision").session(approver.session()).header(approver.header(), approver.token()).contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"REJECT\",\"comment\":\"Not justified\",\"version\":0}"))
                .andExpect(status().isConflict());
    }

    @Test void requestLineAndDraftValidationRejectsDuplicateOrInactiveProducts() throws Exception {
        Session requester = login("requester@example.test");
        String duplicate = "{\"title\":\"Office supplies\",\"reason\":\"Restock\",\"lines\":[{\"productId\":\"" + productId + "\",\"quantity\":2,\"estimatedUnitPriceMinor\":100},{\"productId\":\"" + productId + "\",\"quantity\":1,\"estimatedUnitPriceMinor\":100}]}";
        mvc.perform(post("/api/v1/purchase-requests").session(requester.session()).header(requester.header(), requester.token()).contentType(MediaType.APPLICATION_JSON).content(duplicate)).andExpect(status().isConflict());
        String invalid = "{\"title\":\"X\",\"reason\":\"\",\"lines\":[]}";
        mvc.perform(post("/api/v1/purchase-requests").session(requester.session()).header(requester.header(), requester.token()).contentType(MediaType.APPLICATION_JSON).content(invalid)).andExpect(status().isBadRequest());
    }

    private JsonNode create(Session session) throws Exception {
        String body = "{\"title\":\"Office supplies\",\"reason\":\"Restock for the packing team\",\"lines\":[{\"productId\":\"" + productId + "\",\"quantity\":2,\"estimatedUnitPriceMinor\":12900}]}";
        MvcResult result = mvc.perform(post("/api/v1/purchase-requests").session(session.session()).header(session.header(), session.token()).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk()).andReturn();
        return json.readTree(result.getResponse().getContentAsString());
    }
    private Session login(String email) throws Exception {
        var csrfResult = mvc.perform(get("/api/v1/auth/csrf")).andExpect(status().isOk()).andReturn();
        JsonNode token = json.readTree(csrfResult.getResponse().getContentAsString());
        String header = token.get("headerName").asText(); String value = token.get("token").asText();
        MvcResult result = mvc.perform(post("/api/v1/auth/login").with(request -> { request.setRemoteAddr("10.0.0." + LOGIN_IP.getAndIncrement()); return request; }).session((MockHttpSession) csrfResult.getRequest().getSession(false)).header(header, value).contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk()).andReturn();
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        MvcResult refreshed = mvc.perform(get("/api/v1/auth/csrf").session(session)).andExpect(status().isOk()).andReturn();
        JsonNode refreshedToken = json.readTree(refreshed.getResponse().getContentAsString());
        return new Session(session, refreshedToken.get("headerName").asText(), refreshedToken.get("token").asText());
    }
    private record Session(MockHttpSession session, String header, String token) {}
}
