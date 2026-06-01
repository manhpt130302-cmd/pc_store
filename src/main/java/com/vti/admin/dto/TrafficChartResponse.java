package com.vti.admin.dto;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrafficChartResponse {
    private LocalDate date;
    private Long visits;
    private Long visitors;
}

