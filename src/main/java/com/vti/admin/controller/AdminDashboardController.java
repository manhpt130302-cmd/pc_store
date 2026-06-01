package com.vti.admin.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vti.admin.dto.DashboardStatsResponse;
import com.vti.admin.dto.DeviceStatsResponse;
import com.vti.admin.dto.FollowersChartResponse;
import com.vti.admin.dto.LocationStatsResponse;
import com.vti.admin.dto.RevenueChartResponse;
import com.vti.admin.dto.TrafficChartResponse;
import com.vti.admin.service.AdminDashboardService;
import com.vti.exception.ApiException;
import com.vti.exception.dto.ApiResponse;

@RestController
@RequestMapping("/api/admin/dashboard")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    @Autowired
    private AdminDashboardService adminDashboardService;

    /**
     * GET /api/admin/dashboard/stats
     * Get dashboard statistics (4 metric cards)
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboardStats() {
        try {
            DashboardStatsResponse stats = adminDashboardService.getDashboardStats();
            ApiResponse<DashboardStatsResponse> response = new ApiResponse<>(
                    0, "Lấy thống kê dashboard thành công", stats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error getting dashboard stats: " + e.getMessage());
            e.printStackTrace();
            throw new ApiException(500, "Lỗi khi lấy thống kê dashboard: " + e.getMessage());
        }
    }

    /**
     * GET /api/admin/dashboard/revenue
     * Get revenue chart data
     * Query params:
     * - period: "day", "week", "month" (default: "month")
     * - days: number of days to look back (default: 30)
     */
    @GetMapping("/revenue")
    public ResponseEntity<ApiResponse<List<RevenueChartResponse>>> getRevenueChart(
            @RequestParam(defaultValue = "month") String period,
            @RequestParam(required = false) Integer days) {
        try {
            List<RevenueChartResponse> data = adminDashboardService.getRevenueChart(period, days);
            ApiResponse<List<RevenueChartResponse>> response = new ApiResponse<>(
                    0, "Lấy dữ liệu biểu đồ doanh thu thành công", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error getting revenue chart: " + e.getMessage());
            e.printStackTrace();
            throw new ApiException(500, "Lỗi khi lấy dữ liệu biểu đồ doanh thu: " + e.getMessage());
        }
    }

    /**
     * GET /api/admin/dashboard/traffic
     * Get traffic chart data
     * Query params:
     * - period: "month" (default: "month")
     */
    @GetMapping("/traffic")
    public ResponseEntity<ApiResponse<List<TrafficChartResponse>>> getTrafficChart(
            @RequestParam(defaultValue = "month") String period) {
        try {
            List<TrafficChartResponse> data = adminDashboardService.getTrafficChart(period);
            ApiResponse<List<TrafficChartResponse>> response = new ApiResponse<>(
                    0, "Lấy dữ liệu biểu đồ lượng truy cập thành công", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error getting traffic chart: " + e.getMessage());
            e.printStackTrace();
            throw new ApiException(500, "Lỗi khi lấy dữ liệu biểu đồ lượng truy cập: " + e.getMessage());
        }
    }

    /**
     * GET /api/admin/dashboard/followers
     * Get followers chart data
     * Query params:
     * - period: "day", "week", "month" (default: "day")
     */
    @GetMapping("/followers")
    public ResponseEntity<ApiResponse<List<FollowersChartResponse>>> getFollowersChart(
            @RequestParam(defaultValue = "day") String period) {
        try {
            List<FollowersChartResponse> data = adminDashboardService.getFollowersChart(period);
            ApiResponse<List<FollowersChartResponse>> response = new ApiResponse<>(
                    0, "Lấy dữ liệu biểu đồ số lượng theo dõi thành công", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error getting followers chart: " + e.getMessage());
            e.printStackTrace();
            throw new ApiException(500, "Lỗi khi lấy dữ liệu biểu đồ số lượng theo dõi: " + e.getMessage());
        }
    }

    /**
     * GET /api/admin/dashboard/devices
     * Get device statistics
     */
    @GetMapping("/devices")
    public ResponseEntity<ApiResponse<List<DeviceStatsResponse>>> getDeviceStats() {
        try {
            List<DeviceStatsResponse> data = adminDashboardService.getDeviceStats();
            ApiResponse<List<DeviceStatsResponse>> response = new ApiResponse<>(
                    0, "Lấy thống kê thiết bị thành công", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error getting device stats: " + e.getMessage());
            e.printStackTrace();
            throw new ApiException(500, "Lỗi khi lấy thống kê thiết bị: " + e.getMessage());
        }
    }

    /**
     * GET /api/admin/dashboard/locations
     * Get location statistics (top cities)
     */
    @GetMapping("/locations")
    public ResponseEntity<ApiResponse<List<LocationStatsResponse>>> getLocationStats() {
        try {
            List<LocationStatsResponse> data = adminDashboardService.getLocationStats();
            ApiResponse<List<LocationStatsResponse>> response = new ApiResponse<>(
                    0, "Lấy thống kê địa điểm thành công", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error getting location stats: " + e.getMessage());
            e.printStackTrace();
            throw new ApiException(500, "Lỗi khi lấy thống kê địa điểm: " + e.getMessage());
        }
    }
}

