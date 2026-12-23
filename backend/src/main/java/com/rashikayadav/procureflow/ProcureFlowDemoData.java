package com.rashikayadav.procureflow;

import com.rashikayadav.procureflow.catalogue.Product;
import com.rashikayadav.procureflow.catalogue.ProductRepository;
import com.rashikayadav.procureflow.identity.AppUser;
import com.rashikayadav.procureflow.identity.AppUserPrincipal;
import com.rashikayadav.procureflow.identity.AppUserRepository;
import com.rashikayadav.procureflow.identity.Role;
import com.rashikayadav.procureflow.orders.CreateOrderInput;
import com.rashikayadav.procureflow.orders.PurchaseOrderService;
import com.rashikayadav.procureflow.orders.ReceiptInput;
import com.rashikayadav.procureflow.orders.ReceiptLineInput;
import com.rashikayadav.procureflow.requests.Decision;
import com.rashikayadav.procureflow.requests.DecisionInput;
import com.rashikayadav.procureflow.requests.PurchaseRequestRepository;
import com.rashikayadav.procureflow.requests.PurchaseRequestService;
import com.rashikayadav.procureflow.requests.RequestDraftInput;
import com.rashikayadav.procureflow.requests.RequestLineInput;
import com.rashikayadav.procureflow.vendors.Vendor;
import com.rashikayadav.procureflow.vendors.VendorRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Configuration
@ConditionalOnProperty(name = "APP_DEMO_SEED", havingValue = "true")
public class ProcureFlowDemoData {
    private static final String REQUEST_TITLE = "DEMO: Warehouse restock for Q1";

    @Bean
    ApplicationRunner loadSyntheticCatalogue(ProductRepository products, VendorRepository vendors,
            AppUserRepository users, PurchaseRequestRepository requests,
            PurchaseRequestService requestService, PurchaseOrderService orderService,
            PasswordEncoder passwordEncoder) {
        return args -> seed(products, vendors, users, requests, requestService, orderService, passwordEncoder);
    }

    void seed(ProductRepository products, VendorRepository vendors, AppUserRepository users,
            PurchaseRequestRepository requests, PurchaseRequestService requestService,
            PurchaseOrderService orderService, PasswordEncoder passwordEncoder) {
        Product boxes = product(products, "DEMO-BOX-01", "Recycled shipping box", "Packaged shipping boxes", "BOX", 20);
        product(products, "DEMO-SCAN-01", "Warehouse barcode scanner", "Handheld inventory scanner", "EACH", 3);
        product(products, "DEMO-TAPE-01", "Packing tape roll", "Heavy duty clear tape", "EACH", 12);
        product(products, "DEMO-GLOVE-01", "Safety work gloves", "Protective warehouse gloves", "PAIR", 10);
        product(products, "DEMO-LABEL-01", "Thermal shipping labels", "4x6 direct thermal labels", "ROLL", 5);

        Vendor supply = vendor(vendors, "orders@sample-supplier.invalid", "Sample Supply Co.", "Demo Contact", "+1 555 010 0100");
        vendor(vendors, "dispatch@sample-parts.invalid", "Sample Parts Ltd.", "Demo Dispatch", "+1 555 010 0101");
        vendor(vendors, "sales@demo-packaging.invalid", "Demo Packaging Works", "Sample Sales", "+1 555 010 0102");

        if (requests.findAll(PageRequest.of(0, 500)).stream().anyMatch(r -> REQUEST_TITLE.equals(r.getTitle()))) return;

        AppUser requester = demoUser(users, passwordEncoder, "requester@demo.invalid", Role.REQUESTER);
        AppUser approver = demoUser(users, passwordEncoder, "approver@demo.invalid", Role.APPROVER);
        AppUser buyer = demoUser(users, passwordEncoder, "buyer@demo.invalid", Role.BUYER);
        AppUser receiver = demoUser(users, passwordEncoder, "receiver@demo.invalid", Role.RECEIVER);
        AppUserPrincipal requesterActor = AppUserPrincipal.from(requester);

        var draft = requestService.create(new RequestDraftInput("DEMO: Draft laptop accessories",
                "Example of a saved draft awaiting submission.",
                List.of(new RequestLineInput(products.findBySkuIgnoreCase("DEMO-SCAN-01").orElseThrow().getId(), 2, 8900L)), null), requesterActor);

        var submitted = requestService.create(new RequestDraftInput("DEMO: Submitted safety supplies",
                "Example request waiting for an approver decision.",
                List.of(new RequestLineInput(products.findBySkuIgnoreCase("DEMO-GLOVE-01").orElseThrow().getId(), 12, 1450L)), null), requesterActor);
        requestService.submit(submitted.id(), submitted.version(), requesterActor);

        var approved = requestService.create(new RequestDraftInput(REQUEST_TITLE,
                "Synthetic example showing approval, purchasing, and partial receiving.",
                List.of(new RequestLineInput(boxes.getId(), 40, 325L),
                        new RequestLineInput(products.findBySkuIgnoreCase("DEMO-TAPE-01").orElseThrow().getId(), 24, 475L)), null), requesterActor);
        var queued = requestService.submit(approved.id(), approved.version(), requesterActor);
        var decision = requestService.decide(approved.id(), new DecisionInput(Decision.APPROVE,
                "Approved for the sample warehouse replenishment.", queued.version()), AppUserPrincipal.from(approver));
        var order = orderService.create(new CreateOrderInput(approved.id(), supply.getId()), AppUserPrincipal.from(buyer));
        orderService.send(order.id());
        var boxLine = order.lines().stream().filter(line -> line.sku().equals("DEMO-BOX-01")).findFirst().orElseThrow();
        orderService.receive(order.id(), "demo-receipt-q1-001",
                new ReceiptInput("DEMO-DELIVERY-001", List.of(new ReceiptLineInput(boxLine.id(), 25, 0))),
                AppUserPrincipal.from(receiver));
    }

    private AppUser demoUser(AppUserRepository users, PasswordEncoder encoder, String email, Role role) {
        return users.findByEmailIgnoreCase(email).orElseGet(() -> users.saveAndFlush(
                new AppUser(email, encoder.encode(UUID.randomUUID().toString()), Set.of(role))));
    }

    private Product product(ProductRepository products, String sku, String name, String description, String unit, long reorder) {
        return products.findBySkuIgnoreCase(sku).orElseGet(() -> products.saveAndFlush(new Product(sku, name, description, unit, reorder)));
    }

    private Vendor vendor(VendorRepository vendors, String email, String name, String contact, String phone) {
        return vendors.findByEmailIgnoreCase(email).orElseGet(() -> vendors.saveAndFlush(new Vendor(name, contact, email, phone)));
    }
}
