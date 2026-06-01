package com.vti.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LocationStatsResponse {
    private String location;
    private Double percentage;
    private Long orderCount;
}

