package com.rashikayadav.procureflow.reports;
import java.util.UUID;
public record StockReportRow(UUID productId,String sku,String name,String unit,long onHand,long reorderPoint,boolean reorderRequired){}
