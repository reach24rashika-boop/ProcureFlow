package com.rashikayadav.procureflow.reports;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.RequestParam;
import com.rashikayadav.procureflow.common.PageEnvelope;
import com.rashikayadav.procureflow.common.Paging;
import java.io.IOException;
@RestController @RequestMapping("/api/v1/reports") public class ReportController{
 private final InventoryReportService reports;private final StockPdfService pdf;
 public ReportController(InventoryReportService reports,StockPdfService pdf){this.reports=reports;this.pdf=pdf;}
 @GetMapping("/summary") SummaryReport summary(){return reports.summary();}
 @GetMapping("/stock") java.util.List<StockReportRow> stock(){return reports.stock();}
 @GetMapping("/activity") PageEnvelope<ActivityResponse> activity(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){Pageable pageable=Paging.page(page,size,"createdAt","desc",java.util.Set.of("createdAt"),"createdAt");return PageEnvelope.from(reports.activity(pageable));}
 @GetMapping(value="/stock.pdf",produces=MediaType.APPLICATION_PDF_VALUE) ResponseEntity<byte[]> stockPdf() throws IOException{return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\"procureflow-stock-report.pdf\"").header(HttpHeaders.CACHE_CONTROL,"no-store").contentType(MediaType.APPLICATION_PDF).body(pdf.generate());}
}
