package com.rashikayadav.procureflow.security;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.rashikayadav.procureflow.catalogue.ProductRepository;
import com.rashikayadav.procureflow.identity.AppUser;
import com.rashikayadav.procureflow.identity.AppUserRepository;
import com.rashikayadav.procureflow.identity.Role;
import com.rashikayadav.procureflow.vendors.VendorRepository;
import com.rashikayadav.procureflow.requests.PurchaseRequestRepository;
import com.rashikayadav.procureflow.requests.ApprovalDecisionRepository;
import com.rashikayadav.procureflow.requests.AuditEventRepository;
import com.rashikayadav.procureflow.orders.PurchaseOrderRepository;
import com.rashikayadav.procureflow.orders.ReceiptRepository;
import com.rashikayadav.procureflow.orders.ReceiptLineRepository;
import com.rashikayadav.procureflow.orders.StockMovementRepository;
import com.rashikayadav.procureflow.orders.OutboxRepository;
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
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class Phase2SecurityIntegrationTests {
    private static final String PASSWORD = "Correct-Horse-23!Long";
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private AppUserRepository users;
    @Autowired private ProductRepository products;
    @Autowired private VendorRepository vendors;
    @Autowired private PurchaseRequestRepository requests;
    @Autowired private ApprovalDecisionRepository decisions;
    @Autowired private AuditEventRepository audit;
    @Autowired private PurchaseOrderRepository orders;
    @Autowired private ReceiptRepository receipts;
    @Autowired private ReceiptLineRepository receiptLines;
    @Autowired private StockMovementRepository movements;
    @Autowired private OutboxRepository outbox;
    @Autowired private PasswordEncoder passwordEncoder;

    @BeforeEach
    void resetData() {
        receiptLines.deleteAll(); receipts.deleteAll(); movements.deleteAll(); outbox.deleteAll(); orders.deleteAll(); decisions.deleteAll(); audit.deleteAll(); requests.deleteAll(); products.deleteAll(); vendors.deleteAll(); users.deleteAll();
        users.saveAndFlush(new AppUser("admin@example.test", passwordEncoder.encode(PASSWORD), Set.of(Role.ADMIN)));
        users.saveAndFlush(new AppUser("buyer@example.test", passwordEncoder.encode(PASSWORD), Set.of(Role.BUYER)));
        users.saveAndFlush(new AppUser("requester@example.test", passwordEncoder.encode(PASSWORD), Set.of(Role.REQUESTER)));
    }

    @Test
    void anonymousIsDeniedAndSecurityHeadersArePresent() throws Exception {
        mvc.perform(get("/api/v1/products")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("AUTHENTICATION_REQUIRED"));
        mvc.perform(get("/api/v1/auth/csrf")).andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().exists("Content-Security-Policy"));
    }

    @Test
    void loginRequiresCsrfAndDoesNotRevealWhetherAnEmailExists() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("admin@example.test", PASSWORD))).andExpect(status().isForbidden());
        Token token = csrf(null);
        mvc.perform(post("/api/v1/auth/login").session(token.session()).header(token.header(), token.value())
                        .contentType(MediaType.APPLICATION_JSON).content(loginJson("missing@example.test", PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Email or password is incorrect."));
    }

    @Test
    void sessionIsHttpOnlyLogoutNeedsCsrfAndInvalidatesTheSession() throws Exception {
        Token initialToken = csrf(null);
        String initialSessionId = initialToken.session().getId();
        MvcResult result = mvc.perform(post("/api/v1/auth/login").session(initialToken.session())
                        .header(initialToken.header(), initialToken.value()).contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("admin@example.test", PASSWORD)))
                .andExpect(status().isOk()).andReturn();
        JsonNode body = json.readTree(result.getResponse().getContentAsString());
        assertThat(body.get("email").asText()).isEqualTo("admin@example.test");
        assertThat(body.has("passwordHash")).isFalse();
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertThat(session.getId()).isNotEqualTo(initialSessionId);
        mvc.perform(get("/api/v1/auth/me").session(session)).andExpect(status().isOk());
        mvc.perform(post("/api/v1/auth/logout").session(session)).andExpect(status().isForbidden());
        Token token = csrf(session);
        mvc.perform(post("/api/v1/auth/logout").session(session).header(token.header(), token.value()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/auth/me").session(session)).andExpect(status().isUnauthorized());
    }

    @Test
    void serverEnforcesRoleBoundariesForProductsVendorsAndUserAdministration() throws Exception {
        AuthSession requester = loginSession("requester@example.test", PASSWORD);
        Token requesterToken = csrf(requester.session());
        mvc.perform(post("/api/v1/products").session(requester.session()).header(requesterToken.header(), requesterToken.value())
                        .contentType(MediaType.APPLICATION_JSON).content(productJson("REQ-1", "Requester item")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/vendors").session(requester.session())).andExpect(status().isForbidden());

        AuthSession buyer = loginSession("buyer@example.test", PASSWORD);
        Token buyerToken = csrf(buyer.session());
        mvc.perform(post("/api/v1/vendors").session(buyer.session()).header(buyerToken.header(), buyerToken.value())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Northwind Supplies\",\"email\":\"orders@northwind.test\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/products").session(buyer.session()).header(buyerToken.header(), buyerToken.value())
                        .contentType(MediaType.APPLICATION_JSON).content(productJson("BUY-1", "Buyer item")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/users").session(buyer.session())).andExpect(status().isForbidden());
    }

    @Test
    void adminProductWriteWorksAndCaseInsensitiveDuplicateSkuIsRejected() throws Exception {
        AuthSession admin = loginSession("admin@example.test", PASSWORD);
        Token token = csrf(admin.session());
        mvc.perform(post("/api/v1/products").session(admin.session()).header(token.header(), token.value())
                        .contentType(MediaType.APPLICATION_JSON).content(productJson("tool-101", "Safety gloves")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.sku").value("TOOL-101"))
                .andExpect(jsonPath("$.onHand").value(0));
        Token refreshed = csrf(admin.session());
        mvc.perform(post("/api/v1/products").session(admin.session()).header(refreshed.header(), refreshed.value())
                        .contentType(MediaType.APPLICATION_JSON).content(productJson("TOOL-101", "Duplicate")))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("SKU_ALREADY_EXISTS"));
    }

    @Test
    void invalidPaginationAndInvalidProductAreRejected() throws Exception {
        AuthSession admin = loginSession("admin@example.test", PASSWORD);
        mvc.perform(get("/api/v1/products?size=1000").session(admin.session())).andExpect(status().isBadRequest());
        Token token = csrf(admin.session());
        mvc.perform(post("/api/v1/products").session(admin.session()).header(token.header(), token.value())
                        .contentType(MediaType.APPLICATION_JSON).content(productJson("X", "x")))
                .andExpect(status().isBadRequest());
    }

    private MvcResult login(String email, String password) throws Exception {
        Token token = csrf(null);
        return mvc.perform(post("/api/v1/auth/login").session(token.session()).header(token.header(), token.value())
                        .contentType(MediaType.APPLICATION_JSON).content(loginJson(email, password)))
                .andExpect(status().isOk()).andReturn();
    }
    private AuthSession loginSession(String email, String password) throws Exception {
        return new AuthSession((MockHttpSession) login(email, password).getRequest().getSession(false));
    }
    private Token csrf(MockHttpSession session) throws Exception {
        var request = get("/api/v1/auth/csrf");
        if (session != null) request.session(session);
        MvcResult result = mvc.perform(request).andExpect(status().isOk()).andReturn();
        JsonNode body = json.readTree(result.getResponse().getContentAsString());
        return new Token(body.get("token").asText(), body.get("headerName").asText(),
                (MockHttpSession) result.getRequest().getSession(false));
    }
    private String loginJson(String email, String password) {
        return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }
    private String productJson(String sku, String name) {
        return "{\"sku\":\"" + sku + "\",\"name\":\"" + name + "\",\"unit\":\"each\",\"reorderPoint\":0}";
    }
    private record Token(String value, String header, MockHttpSession session) {}
    private record AuthSession(MockHttpSession session) {}
}
