package com.vti.admin.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vti.admin.dto.DashboardStatsResponse;
import com.vti.admin.dto.DeviceStatsResponse;
import com.vti.admin.dto.FollowersChartResponse;
import com.vti.admin.dto.LocationStatsResponse;
import com.vti.admin.dto.RevenueChartResponse;
import com.vti.admin.dto.TrafficChartResponse;
import com.vti.auth.repository.UserRepository;
import com.vti.customers.repository.CustomersRepository;
import com.vti.entity.Order;
import com.vti.entity.OrderStatus;
import com.vti.entity.PaymentStatus;
import com.vti.order.repository.OrderRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

@Service
@Transactional
public class AdminDashboardService {

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private CustomersRepository customersRepository;

	@PersistenceContext
	private EntityManager entityManager;

	/**
	 * Get dashboard statistics (4 metric cards)
	 */
	public DashboardStatsResponse getDashboardStats() {
		LocalDate today = LocalDate.now();
		LocalDateTime todayStart = today.atStartOfDay();
		LocalDateTime todayEnd = today.atTime(23, 59, 59);

		LocalDate yesterday = today.minusDays(1);
		LocalDateTime yesterdayStart = yesterday.atStartOfDay();
		LocalDateTime yesterdayEnd = yesterday.atTime(23, 59, 59);

		// 1. Hiện Có (Current Balance) - Tổng số dư từ tất cả đơn hàng đã thanh toán
		BigDecimal currentBalance = calculateCurrentBalance();
		BigDecimal previousBalance = calculatePreviousBalance(yesterday);
		Double currentBalanceChangePercent = calculatePercentageChange(currentBalance, previousBalance);

		// 2. Doanh thu hôm nay
		BigDecimal todayRevenue = calculateTodayRevenue(todayStart, todayEnd);
		BigDecimal yesterdayRevenue = calculateTodayRevenue(yesterdayStart, yesterdayEnd);
		Double todayRevenueChangePercent = calculatePercentageChange(todayRevenue, yesterdayRevenue);
		Integer todayOrders = countTodayOrders(todayStart, todayEnd);

		// 3. Hôm nay (Visits) - Sử dụng số lượng user đăng nhập hoặc tạo tài khoản hôm
		// nay
		Long todayVisits = countTodayVisits(todayStart, todayEnd);
		Long yesterdayVisits = countTodayVisits(yesterdayStart, yesterdayEnd);
		Double todayVisitsChangePercent = calculatePercentageChange(BigDecimal.valueOf(todayVisits),
				BigDecimal.valueOf(yesterdayVisits));
		Long todayVisitors = countTodayVisitors(todayStart, todayEnd);

		// 4. Theo Dõi (Followers) - Số lượng customers
		Integer followers = countTotalCustomers();
		Integer previousFollowers = countPreviousCustomers(yesterday);
		Double followersChangePercent = calculatePercentageChange(BigDecimal.valueOf(followers),
				BigDecimal.valueOf(previousFollowers));
		BigDecimal averageOrderValue = calculateAverageOrderValue();

		return DashboardStatsResponse.builder().currentBalance(currentBalance)
				.currentBalanceChangePercent(currentBalanceChangePercent).todayRevenue(todayRevenue)
				.todayRevenueChangePercent(todayRevenueChangePercent).todayOrders(todayOrders).todayVisits(todayVisits)
				.todayVisitsChangePercent(todayVisitsChangePercent).todayVisitors(todayVisitors).followers(followers)
				.followersChangePercent(followersChangePercent).averageOrderValue(averageOrderValue).build();
	}

	/**
	 * Get revenue chart data
	 * 
	 * @param period: "day", "week", "month"
	 * @param days:   number of days to look back
	 */
	public List<RevenueChartResponse> getRevenueChart(String period, Integer days) {
		List<RevenueChartResponse> result = new ArrayList<>();
		LocalDate endDate = LocalDate.now();
		LocalDate startDate = endDate.minusDays(days != null ? days : 30);

		for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
			LocalDateTime dateStart = date.atStartOfDay();
			LocalDateTime dateEnd = date.atTime(23, 59, 59);

			BigDecimal revenue = calculateTodayRevenue(dateStart, dateEnd);
			Integer orderCount = countTodayOrders(dateStart, dateEnd);

			result.add(RevenueChartResponse.builder().date(date).revenue(revenue).orderCount(orderCount).build());
		}

		return result;
	}

	/**
	 * Get traffic chart data
	 * 
	 * @param period: "month" for monthly view
	 */
	public List<TrafficChartResponse> getTrafficChart(String period) {
		List<TrafficChartResponse> result = new ArrayList<>();
		LocalDate endDate = LocalDate.now();
		LocalDate startDate = endDate.minusDays(30); // Last 30 days

		for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
			LocalDateTime dateStart = date.atStartOfDay();
			LocalDateTime dateEnd = date.atTime(23, 59, 59);

			Long visits = countTodayVisits(dateStart, dateEnd);
			Long visitors = countTodayVisitors(dateStart, dateEnd);

			result.add(TrafficChartResponse.builder().date(date).visits(visits).visitors(visitors).build());
		}

		return result;
	}

	/**
	 * Get followers chart data
	 * 
	 * @param period: "day", "week", "month"
	 */
	public List<FollowersChartResponse> getFollowersChart(String period) {
		List<FollowersChartResponse> result = new ArrayList<>();
		LocalDate endDate = LocalDate.now();
		int days = period.equals("day") ? 7 : period.equals("week") ? 30 : 90;
		LocalDate startDate = endDate.minusDays(days);

		for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
			Integer followers = countCustomersByDate(date);

			result.add(FollowersChartResponse.builder().date(date).followers(followers).build());
		}

		return result;
	}

	/**
	 * Get device statistics
	 */
	public List<DeviceStatsResponse> getDeviceStats() {
		// Since we don't have device tracking table, we'll use mock data
		// In production, this should come from an analytics/tracking table
		List<DeviceStatsResponse> result = new ArrayList<>();
		result.add(DeviceStatsResponse.builder().deviceType("Điện Thoại").percentage(96.42).build());
		result.add(DeviceStatsResponse.builder().deviceType("Máy Tính").percentage(2.76).build());
		result.add(DeviceStatsResponse.builder().deviceType("Tablet").percentage(0.82).build());
		result.add(DeviceStatsResponse.builder().deviceType("TV").percentage(12.3).build());
		return result;
	}

	/**
	 * Get location statistics (top cities by orders)
	 */
	public List<LocationStatsResponse> getLocationStats() {
		// Get top cities from user addresses in orders
		String sql = "SELECT ua.city, COUNT(DISTINCT o.order_id) as order_count " + "FROM orders o "
				+ "JOIN user_addresses ua ON o.address_id = ua.address_id "
				+ "WHERE o.created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY) " + "GROUP BY ua.city "
				+ "ORDER BY order_count DESC " + "LIMIT 10";

		Query query = entityManager.createNativeQuery(sql);
		@SuppressWarnings("unchecked")
		List<Object[]> results = query.getResultList();

		// Calculate total orders for percentage
		Long totalOrders = results.stream().mapToLong(row -> ((Number) row[1]).longValue()).sum();

		List<LocationStatsResponse> locationStats = new ArrayList<>();
		for (Object[] row : results) {
			String city = (String) row[0];
			Long orderCount = ((Number) row[1]).longValue();
			Double percentage = totalOrders > 0 ? (orderCount.doubleValue() / totalOrders.doubleValue()) * 100 : 0.0;

			locationStats.add(LocationStatsResponse.builder().location(city).percentage(percentage)
					.orderCount(orderCount).build());
		}

		// If no data, return mock data
		if (locationStats.isEmpty()) {
			locationStats
					.add(LocationStatsResponse.builder().location("Hà Nội").percentage(54.0).orderCount(100L).build());
			locationStats.add(LocationStatsResponse.builder().location("TP. Hồ Chí Minh").percentage(32.0)
					.orderCount(60L).build());
			locationStats.add(
					LocationStatsResponse.builder().location("Hải Phòng").percentage(27.0).orderCount(50L).build());
			locationStats
					.add(LocationStatsResponse.builder().location("Nghệ An").percentage(25.0).orderCount(45L).build());
		}

		return locationStats;
	}

	// Helper methods

	private BigDecimal calculateCurrentBalance() {
		List<Order> paidOrders = orderRepository
				.findAll().stream().filter(o -> o.getPaymentstatus() == PaymentStatus.COMPLETED
						&& o.getStatus() != OrderStatus.CANCELLED && o.getFinalamount() != null)
				.collect(Collectors.toList());

		return paidOrders.stream().map(Order::getFinalamount).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	private BigDecimal calculatePreviousBalance(LocalDate date) {
		LocalDateTime dateEnd = date.atTime(23, 59, 59);
		List<Order> paidOrders = orderRepository.findAll().stream()
				.filter(o -> o.getPaymentstatus() == PaymentStatus.COMPLETED && o.getStatus() != OrderStatus.CANCELLED
						&& o.getFinalamount() != null && o.getCreatedAt() != null && !o.getCreatedAt().isAfter(dateEnd))
				.collect(Collectors.toList());

		return paidOrders.stream().map(Order::getFinalamount).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	private BigDecimal calculateTodayRevenue(LocalDateTime start, LocalDateTime end) {
		List<Order> orders = orderRepository.findAll().stream()
				.filter(o -> o.getCreatedAt() != null && !o.getCreatedAt().isBefore(start)
						&& !o.getCreatedAt().isAfter(end) && o.getPaymentstatus() == PaymentStatus.COMPLETED
						&& o.getStatus() != OrderStatus.CANCELLED)
				.collect(Collectors.toList());

		return orders.stream().map(Order::getFinalamount).filter(amount -> amount != null).reduce(BigDecimal.ZERO,
				BigDecimal::add);
	}

	private Integer countTodayOrders(LocalDateTime start, LocalDateTime end) {
		return (int) orderRepository.findAll().stream()
				.filter(o -> o.getCreatedAt() != null && !o.getCreatedAt().isBefore(start)
						&& !o.getCreatedAt().isAfter(end) && o.getStatus() != OrderStatus.CANCELLED)
				.count();
	}

	private Long countTodayVisits(LocalDateTime start, LocalDateTime end) {
		// Using new user registrations as proxy for visits
		// In production, this should come from analytics/tracking table
		return userRepository.findAll().stream().filter(
				u -> u.getCreatedAt() != null && !u.getCreatedAt().isBefore(start) && !u.getCreatedAt().isAfter(end))
				.count();
	}

	private Long countTodayVisitors(LocalDateTime start, LocalDateTime end) {
		// Using unique users who created orders today as proxy for visitors
		return orderRepository.findAll().stream()
				.filter(o -> o.getCreatedAt() != null && !o.getCreatedAt().isBefore(start)
						&& !o.getCreatedAt().isAfter(end))
				.map(Order::getUser).filter(user -> user != null).map(user -> user.getUserId()).distinct().count();
	}

	private Integer countTotalCustomers() {
		return (int) customersRepository.count();
	}

	private Integer countPreviousCustomers(LocalDate date) {
		LocalDateTime dateEnd = date.atTime(23, 59, 59);
		return (int) customersRepository.findAll().stream()
				.filter(c -> c.getCreatedAt() != null && !c.getCreatedAt().isAfter(dateEnd)).count();
	}

	private Integer countCustomersByDate(LocalDate date) {
		LocalDateTime dateStart = date.atStartOfDay();
		LocalDateTime dateEnd = date.atTime(23, 59, 59);
		return (int) customersRepository.findAll().stream().filter(c -> c.getCreatedAt() != null
				&& !c.getCreatedAt().isBefore(dateStart) && !c.getCreatedAt().isAfter(dateEnd)).count();
	}

	private BigDecimal calculateAverageOrderValue() {
		List<Order> paidOrders = orderRepository
				.findAll().stream().filter(o -> o.getPaymentstatus() == PaymentStatus.COMPLETED
						&& o.getStatus() != OrderStatus.CANCELLED && o.getFinalamount() != null)
				.collect(Collectors.toList());

		if (paidOrders.isEmpty()) {
			return BigDecimal.ZERO;
		}

		BigDecimal total = paidOrders.stream().map(Order::getFinalamount).reduce(BigDecimal.ZERO, BigDecimal::add);

		return total.divide(BigDecimal.valueOf(paidOrders.size()), 0, RoundingMode.HALF_UP);
	}

	private Double calculatePercentageChange(BigDecimal current, BigDecimal previous) {
		if (previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
			return current.compareTo(BigDecimal.ZERO) > 0 ? 100.0 : 0.0;
		}
		BigDecimal change = current.subtract(previous);
		BigDecimal percentChange = change.divide(previous, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
		return percentChange.doubleValue();
	}
}
