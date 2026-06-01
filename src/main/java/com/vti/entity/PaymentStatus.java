package com.vti.entity;

public enum PaymentStatus {
	PENDING, // Chờ thanh toán
	PROCESSING, // Đang xử lý
	COMPLETED, // Đã thanh toán thành công
	FAILED, // Thất bại
	CANCELLED, // Đã hủy
	PAID, REFUNDED // Đã hoàn tiền
}
