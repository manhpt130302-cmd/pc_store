package com.vti.order.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vti.auth.repository.UserRepository;
import com.vti.cart.repository.CartItemRepository;
import com.vti.cart.repository.CartRepository;
import com.vti.cart.service.CartService;
import com.vti.discounts.repository.DiscountsRepository;
import com.vti.entity.CartItem;
import com.vti.entity.Discount;
import com.vti.entity.Order;
import com.vti.entity.OrderDetail;
import com.vti.entity.OrderStatus;
import com.vti.entity.PaymentMethodEnum;
import com.vti.entity.Products;
import com.vti.entity.Reservation;
import com.vti.entity.ReservationStatus;
import com.vti.entity.User;
import com.vti.entity.UserAddress;
import com.vti.order.dto.CheckDiscoutResponse;
import com.vti.order.dto.OrderDetailResponse;
import com.vti.order.dto.OrderResponse;
import com.vti.order.form.CheckDiscountFrom;
import com.vti.order.form.CreateOrderRequest;
import com.vti.order.repository.OrderDetailRepository;
import com.vti.order.repository.OrderRepository;
import com.vti.reservation.service.ReservationService;
import com.vti.specification.OrderSpecification;
import com.vti.userAddress.repository.UserAddressRepository;

@Service
public class OrderService implements IOrderService {
	@Autowired
	private ReservationService reservationService;

	@Autowired
	private OrderRepository orderRepository;
	@Autowired
	private OrderDetailRepository orderDetailRepository;
	@Autowired
	private CartRepository cartRepository;
	@Autowired
	private CartItemRepository cartItemRepository;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private DiscountsRepository discountsRepository;
	@Autowired
	private UserAddressRepository userAddressRepository;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public OrderResponse creatOrder(String email, CreateOrderRequest req) {
		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));

		Order order = new Order();
		order.setUser(user);
//		order = orderRepository.save(order);
		List<CartItem> listCartItemsOrder = new ArrayList<>();
		for (Integer id : req.getIdCartItemList()) {
			CartItem ci = cartItemRepository.getReferenceById(id);
			listCartItemsOrder.add(ci);
		}

//		
		if (listCartItemsOrder.isEmpty()) {
			throw new RuntimeException("Cart items not found");
		}
		UserAddress userAddress = userAddressRepository.findById(req.getAddressId())
				.orElseThrow(() -> new RuntimeException("not found userAddressid " + req.getAddressId()));

		Discount discount = null;
		if (req.getCodeDiscount() != null && !req.getCodeDiscount().isEmpty()) {
			discount = discountsRepository.findByCode(req.getCodeDiscount()).orElse(null);
		}
		// 1. Tính toán tổng tiền
		BigDecimal subtotal = calculateSubtotal(listCartItemsOrder, discount);
		BigDecimal discountAmount = calculateDiscountAmount(subtotal, discount);
		BigDecimal totalAfterDiscount = subtotal.subtract(discountAmount);
		BigDecimal taxAmount = calculateTaxAmount(totalAfterDiscount, new BigDecimal("0.08")); // 8% VAT
		BigDecimal shippingFee = calculateShippingFee(req.getShippingMethod());
		BigDecimal finalAmount = totalAfterDiscount.add(taxAmount).add(shippingFee);

		// 2. Tạo Order

		order.setUser(user);
		order.setAddress(userAddress);
		order.setSubtotal(subtotal);
		order.setDiscount(discount);
		order.setDiscountamount(discountAmount);
		order.setTotalafterdiscount(totalAfterDiscount);
		order.setTaxamount(taxAmount);
		order.setShippingfee(shippingFee);
		order.setFinalamount(finalAmount);
//		order.setStatus(Order.OrderStatus.NEW);
//		order.setWarehousestatus(Order.WarehouseStatus.PENDING_PICK);
//		order.setPaymentmethod(req.getPaymentMethod().toUpperCase());

		order.setPaymentmethod(PaymentMethodEnum.valueOf(req.getPaymentMethod().toUpperCase()));

//		order.setPaymentstatus(Order.PaymentStatus.PENDING);
		order.setNotes(req.getPaymentNote());
		order.setCreatedAt(LocalDateTime.now());
		order.setUpdatedAt(LocalDateTime.now());
		order.setCreatedBy(user);

		// Lưu Order trước
		Order savedOrder = orderRepository.save(order);
		try {
			List<OrderDetail> orderDetails = createOrderDetails(savedOrder, listCartItemsOrder, discount);
			savedOrder.setOrderDetails(orderDetails);
		} catch (Exception e) {
			throw new RuntimeException(e.getMessage());
		}

		cartItemRepository.deleteAll(listCartItemsOrder);

		return convertToOrderResponse(savedOrder);
	}

// tổng số tiền đơn hàng
	private BigDecimal calculateSubtotal(List<CartItem> cartItems, Discount discount) {
		BigDecimal total = BigDecimal.ZERO;

		for (CartItem item : cartItems) {
			// Bước 1: Xác định giá gốc của sản phẩm (giá khuyến mãi hoặc giá niêm yết)
			BigDecimal basePrice;
			if (item.getDiscountedPrice() != null) {
				basePrice = item.getDiscountedPrice(); // Giá đã giảm trên sản phẩm
			} else {
				basePrice = item.getUnitPrice(); // Giá gốc
			}

			// Bước 2: Áp dụng thêm mã giảm giá (nếu có)
			BigDecimal finalPrice = basePrice;
			if (discount != null && discount.getIsActive()) {
				// Tính số tiền được giảm từ mã giảm giá
				BigDecimal discountAmount = basePrice.multiply(discount.getDiscountpercent())
						.divide(BigDecimal.valueOf(100), 0, java.math.RoundingMode.HALF_UP);
				// Giá sau khi áp dụng mã giảm giá
				finalPrice = basePrice.subtract(discountAmount);
			}

			// Bước 3: Tính tổng tiền cho sản phẩm = giá cuối × số lượng
			BigDecimal itemTotal = finalPrice.multiply(BigDecimal.valueOf(item.getQuantity()));

			// Bước 4: Cộng dồn vào tổng
			total = total.add(itemTotal);
		}

		return total;
	}

	// HÀM TÍNH SỐ TIỀN ĐƯỢC GIẢM TỪ MÃ GIẢM GIÁ
	private BigDecimal calculateDiscountAmount(BigDecimal subtotal, Discount discount) {
		if (discount == null) {
			return BigDecimal.ZERO;
		}

		// Tính số tiền được giảm: subtotal × (discountPercent / 100)
		BigDecimal discountAmount = subtotal.multiply(discount.getDiscountpercent()).divide(BigDecimal.valueOf(100), 0,
				java.math.RoundingMode.HALF_UP);

		return discountAmount;
	}

	// HÀM TÍNH THUẾ VAT
	private BigDecimal calculateTaxAmount(BigDecimal amount, BigDecimal taxRate) {
		// Tính thuế: amount × taxRate
		BigDecimal taxAmount = amount.multiply(taxRate).setScale(0, java.math.RoundingMode.HALF_UP);
		return taxAmount;
	}

	// HÀM TÍNH PHÍ VẬN CHUYỂN
	private BigDecimal calculateShippingFee(String shippingMethod) {
		// Logic tính phí vận chuyển dựa trên phương thức
		if ("EXPRESS".equalsIgnoreCase(shippingMethod)) {
			return new BigDecimal("50000"); // Giao hàng nhanh: 50,000đ
		} else if ("STANDARD".equalsIgnoreCase(shippingMethod)) {
			return new BigDecimal("30000"); // Giao hàng tiêu chuẩn: 30,000đ
		} else {
			return new BigDecimal("25000"); // Mặc định: 25,000đ
		}
	}

	// HÀM TẠO ORDER DETAILS TỪ CART ITEMS
	@Transactional(rollbackFor = Exception.class)
	private List<OrderDetail> createOrderDetails(Order order, List<CartItem> cartItems, Discount discount) {
		List<OrderDetail> orderDetails = new ArrayList<>();

		for (CartItem cartItem : cartItems) {
			try {
				OrderDetail orderDetail = new OrderDetail();

				// Thông tin cơ bản
				orderDetail.setOrder(order);
				orderDetail.setProducts(cartItem.getProduct());
				orderDetail.setQuantity(cartItem.getQuantity());
				orderDetail.setUnitprice(cartItem.getUnitPrice());

				// Tính giá cuối cùng cho sản phẩm này
				BigDecimal basePrice = getAppliedPrice(cartItem);
				BigDecimal finalPricePerItem = applyDiscountToItem(basePrice, discount);
				BigDecimal itemTotal = finalPricePerItem.multiply(BigDecimal.valueOf(cartItem.getQuantity()));

				orderDetail.setFinalprice(itemTotal);

				// Tính % discount áp dụng cho sản phẩm này

				if (discount != null) {
					orderDetail.setDiscountpercent(discount.getDiscountpercent());
				} else {
					orderDetail.setDiscountpercent(BigDecimal.ZERO);
				}
				BigDecimal taxRate = new BigDecimal("0.08");
				// Lưu thông tin sản phẩm tại thời điểm mua
				orderDetail.setProductsnapshot(createProductSnapshot(cartItem.getProduct()));

				// Thông tin audit
				orderDetail.setCreatedAt(LocalDateTime.now());
				orderDetail.setUpdatedAt(LocalDateTime.now());
				orderDetail.setCreatedBy(order.getCreatedBy());

				orderDetailRepository.save(orderDetail);

				Products productsOder = cartItem.getProduct();

				int stock_reservation = productsOder.getStock() - reservationService
						.totalRevervationAlive(productsOder.getProductId(), ReservationStatus.ACTIVE);
				if ((cartItem.getQuantity() > stock_reservation)) {
					throw new RuntimeException(
							"số lượng hàng không đủ cho sản phẩm có id " + productsOder.getProductId());
				}
//				tạo mới reservation
				Reservation reservationNew = reservationService.creatReservation(productsOder.getProductId(),
						orderDetail.getOrderDetailId());
				orderDetails.add(orderDetail);

			} catch (Exception e) {
				throw new RuntimeException(e.getMessage());
			}

		}

		return orderDetails;

	}

	// HÀM LẤY GIÁ ÁP DỤNG CHO SẢN PHẨM
	private BigDecimal getAppliedPrice(CartItem item) {
		if (item.getDiscountedPrice() != null) {
			return item.getDiscountedPrice();
		}
		return item.getUnitPrice();
	}

	// HÀM TẠO SNAPSHOT THÔNG TIN SẢN PHẨM
	private String createProductSnapshot(Products product) {

		try {
			// Sử dụng ObjectMapper để tạo JSON an toàn
			ObjectMapper mapper = new ObjectMapper();
			Map<String, Object> productMap = new HashMap<>();
			productMap.put("productId", product.getProductId());
			productMap.put("productName", product.getProductName());
			productMap.put("brand", product.getBrand() != null ? product.getBrand() : "");
			productMap.put("sku", product.getSku() != null ? product.getSku() : "");
			productMap.put("unitPrice", product.getPrice() != null ? product.getPrice().toString() : "0");

			return mapper.writeValueAsString(productMap);
		} catch (Exception e) {
			// Fallback nếu có lỗi JSON
			return String.format("{\"productId\": %d, \"productName\": \"%s\"}", product.getProductId(),
					product.getProductName() != null ? product.getProductName().replace("\"", "\\\"") : "");
		}

	}

	// HÀM ÁP DỤNG MÃ GIẢM GIÁ CHO TỪNG SẢN PHẨM
	private BigDecimal applyDiscountToItem(BigDecimal price, Discount discount) {
		if (discount != null && discount.getIsActive()) {
			// Tính số tiền được giảm từ mã giảm giá
			BigDecimal discountAmount = price.multiply(discount.getDiscountpercent()).divide(BigDecimal.valueOf(100), 0,
					java.math.RoundingMode.HALF_UP);
			// Giá sau khi áp dụng mã giảm giá
			return price.subtract(discountAmount);
		}
		return price;
	}

	@Autowired
	private CartService cartService;

	private List<OrderDetailResponse> orderDetailToOrderDetailResponses(Order order) {
		List<OrderDetail> listOdeDetails = orderDetailRepository.findByOrder(order);
		List<OrderDetailResponse> listOrderDetailResponses = new ArrayList<>();
		for (OrderDetail orderDetail : listOdeDetails) {
//			List<CartItem> listCartItems = cartItemRepository.findByOrderDetail(orderDetail);
//
//			List<CartItemResponse> listCartItemResponses = new ArrayList<>();
//			for (CartItem cartItem : listCartItems) {
//				CartItemResponse cartItemResponse = new CartItemResponse();
//				cartItemResponse = cartService.cartItemResponseToCartItem(cartItem, cartItemResponse);
//				listCartItemResponses.add(cartItemResponse);
//			}
			OrderDetailResponse orderDetailResponse = new OrderDetailResponse();
			orderDetailResponse.setOrderDetailId(orderDetail.getOrderDetailId());
			orderDetailResponse.setQuantity(orderDetail.getQuantity());
			orderDetailResponse.setUnitprice(orderDetail.getUnitprice());
			orderDetailResponse.setTaxrate(orderDetail.getTaxrate());
			orderDetailResponse.setTaxamount(orderDetail.getTaxamount());
			orderDetailResponse.setDiscountpercent(orderDetail.getDiscountpercent());
			orderDetailResponse.setFinalprice(orderDetail.getFinalprice());
			orderDetailResponse.setProductsnapshot(orderDetail.getProductsnapshot());
			orderDetailResponse.setCreatedAt(orderDetail.getCreatedAt());
			orderDetailResponse.setUpdatedAt(orderDetail.getUpdatedAt());
			orderDetailResponse.setProductname(orderDetail.getProducts().getProductName());

			listOrderDetailResponses.add(orderDetailResponse);

		}

		return listOrderDetailResponses;
	}

	private OrderResponse convertToOrderResponse(Order order) {
		OrderResponse response = new OrderResponse();
		response.setOrderId(order.getOrderId());
		response.setEmailOrder(order.getAddress().getEmailOrder());
		response.setRecipientName(order.getAddress().getRecipientName());
		response.setPhone(order.getAddress().getPhone());
		response.setAddressLine(order.getAddress().getAddressLine());
		response.setWard(order.getAddress().getWard());
		response.setCity(order.getAddress().getCity());
		response.setNotes(order.getNotes());
		response.setStatus(order.getStatus().toString());
		response.setCreatedAt(order.getCreatedAt());
		response.setShippingfee(order.getShippingfee());
		response.setTaxamount(order.getTaxamount());
		response.setDiscountamount(order.getDiscountamount());

		response.setSubtotal(order.getSubtotal());
		response.setTotalafterdiscount(order.getTotalafterdiscount());

		if (order.getTaxrate() != null) {
			response.setTaxrate(order.getTaxrate());
		} else {
			response.setTaxrate(new BigDecimal("0.08"));
		}

		response.setFinalamount(order.getFinalamount());
		response.setPaymentmethod(order.getPaymentmethod().toString());

		response.setOrderDetailResponses(orderDetailToOrderDetailResponses(order));
		return response;
	}

	@Override
	@Transactional
	public void deleteOrder(String email, Integer orderIdDelete) {

		try {
			User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
			Order order = orderRepository.findById(orderIdDelete)
					.orElseThrow(() -> new RuntimeException("Order not found with id: " + orderIdDelete));
//			List<Order> listOrders = orderRepository.findByUser(user);
//			for (Order order : listOrders) {
			if (order.getUser() == user) {

				order.setStatus(OrderStatus.CANCELLED);
//				orderDetailRepository.deleteByOrder_OrderId(orderIdDelete);
//				orderRepository.deleteById(orderIdDelete);
				return;
			}

//			}
		} catch (Exception e) {
			throw new RuntimeException("không đúng user");
		}

	}

	@Override
	public CheckDiscoutResponse checkDiscount(CheckDiscountFrom req) {
		Discount discount = discountsRepository.findByCode(req.getCode())
				.orElseThrow(() -> new RuntimeException("discount not exist"));
		if (discount != null && discount.getIsActive()) {
			CheckDiscoutResponse discoutResponse = new CheckDiscoutResponse();
			discoutResponse.setCode(discount.getCode());
			discoutResponse.setDiscountpercent(discount.getDiscountpercent());
			discoutResponse.setStartdate(discount.getStartdate());
			discoutResponse.setEnddate(discount.getEnddate());
			return discoutResponse;
		} else {
			return null;
		}
	}

	@Override
	public Page<OrderResponse> getAllOrder(String email, Pageable pageable, String search) {
		try {
			User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
//			Specification<Order> spec = OrderSpecification.build(search);
//			Page<Order> listOrder = orderRepository.findByUser(user, pageable);

			Specification<Order> spec = Specification.where(OrderSpecification.hasUser(user) // Thêm điều kiện user
			).and(OrderSpecification.build(search)); // Thêm điều kiện search

			Page<Order> listOrder = orderRepository.findAll(spec, pageable);

			Page<OrderResponse> listOrderResponse = listOrder.map(new Function<Order, OrderResponse>() {

				@Override
				public OrderResponse apply(Order t) {
					OrderResponse orderResponse = convertToOrderResponse(t);
					return orderResponse;
				}

			});
			return listOrderResponse;
		} catch (Exception e) {
			throw new RuntimeException(e.getMessage());
		}

	}

}
