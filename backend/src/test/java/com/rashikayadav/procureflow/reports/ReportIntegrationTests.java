package com.rashikayadav.procureflow.reports;
import com.rashikayadav.procureflow.catalogue.Product;
import com.rashikayadav.procureflow.catalogue.ProductRepository;
import com.rashikayadav.procureflow.identity.AppUser;
import com.rashikayadav.procureflow.identity.AppUserRepository;
import com.rashikayadav.procureflow.identity.Role;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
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
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("local") class ReportIntegrationTests{
 @Autowired MockMvc mvc;@Autowired AppUserRepository users;@Autowired ProductRepository products;@Autowired PasswordEncoder encoder;
 @Test void stockSummaryAndDownloadedPdfMatchPersistedCatalogue()throws Exception{String email="reporter@example.test";users.findByEmailIgnoreCase(email).orElseGet(()->users.saveAndFlush(new AppUser(email,encoder.encode("Correct-Horse-23!Long"),Set.of(Role.BUYER))));String sku="REPORT-"+UUID.randomUUID().toString().substring(0,8);products.saveAndFlush(new Product(sku,"Report Widget",null,"EACH",2));
  MvcResult c=mvc.perform(get("/api/v1/auth/csrf")).andExpect(status().isOk()).andReturn();tools.jackson.databind.JsonNode token=new tools.jackson.databind.ObjectMapper().readTree(c.getResponse().getContentAsString());MvcResult l=mvc.perform(post("/api/v1/auth/login").session((MockHttpSession)c.getRequest().getSession(false)).header(token.get("headerName").asText(),token.get("token").asText()).contentType(MediaType.APPLICATION_JSON).content("{\"email\":\""+email+"\",\"password\":\"Correct-Horse-23!Long\"}")).andExpect(status().isOk()).andReturn();MockHttpSession session=(MockHttpSession)l.getRequest().getSession(false);
  mvc.perform(get("/api/v1/reports/summary").session(session)).andExpect(status().isOk()).andExpect(jsonPath("$.activeProducts").isNumber());MvcResult pdf=mvc.perform(get("/api/v1/reports/stock.pdf").session(session)).andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_PDF)).andReturn();try(var document=Loader.loadPDF(pdf.getResponse().getContentAsByteArray())){String text=new PDFTextStripper().getText(document);assertThat(text).contains("ProcureFlow - Stock and Reorder Report",sku,"Report Widget");}
 }
}
