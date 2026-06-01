package com.vti.admin.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsResponse {
    // Hiện Có (Current Balance)
    private BigDecimal currentBalance;
    private Double currentBalanceChangePercent;

    // Doanh thu hôm nay
    private BigDecimal todayRevenue;
    private Double todayRevenueChangePercent;
    private Integer todayOrders;

    // Hôm nay (Visits)
    private Long todayVisits;
    private Double todayVisitsChangePercent;
    private Long todayVisitors;

    // Theo Dõi (Followers)
    private Integer followers;
    private Double followersChangePercent;
    private BigDecimal averageOrderValue;
}

