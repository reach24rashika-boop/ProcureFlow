package com.rashikayadav.procureflow.reports;
import java.time.Instant;
public record SummaryReport(long activeProducts,long activeVendors,long totalUnitsOnHand,long reorderRequired,long requestsAwaitingApproval,long approvedRequests,long openPurchaseOrders,long pendingNotifications,Instant generatedAt){}
