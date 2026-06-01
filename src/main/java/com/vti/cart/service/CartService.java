package com.vti.cart.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vti.auth.repository.UserRepository;
import com.vti.cart.dto.CartItemResponse;
import com.vti.cart.dto.CartResponse;
import com.vti.cart.form.CartFrom;
import com.vti.cart.form.RemoveItemFrom;
import com.vti.cart.repository.CartItemRepository;
import com.vti.cart.repository.CartRepository;
import com.vti.discounts.repository.DiscountsRepository;
import com.vti.entity.Cart;
import com.vti.entity.CartItem;
import com.vti.entity.Products;
import com.vti.entity.User;
import com.vti.products.repository.ProductRepository;
import com.vti.specification.CartItemSpecification;

@Service
@Transactional
public class CartService implements ICartService {
	List<Cart> listCarts = new ArrayList<>();
	@Autowired
	private ProductRepository productRepository;
	@Autowired
	private CartRepository cartRepository;
	@Autowired
	private UserRepository userRepository;

	@Autowired
	private CartItemRepository cartItemRepository;
	@Autowired
	private DiscountsRepository discountsRepository;

// hàm chuyển cartItem về cartItemResponse
	public CartItemResponse cartItemResponseToCartItem(CartItem cartItem, CartItemResponse cartItemResponse) {

		cartItemResponse.setCartItemId(cartItem.getCartItemId());
		cartItemResponse.setCartID(cartItem.getCart().getCartId());
		cartItemResponse.setProductID(cartItem.getProduct().getProductId());
		cartItemResponse.setQuantity(cartItem.getQuantity());
		cartItemResponse.setUnitPrice(cartItem.getUnitPrice());
		cartItemResponse.setDiscountedPrice(cartItem.getDiscountedPrice());
		cartItemResponse.setCreatedAt(cartItem.getCreatedAt());
		cartItemResponse.setUpdatedAt(cartItem.getUpdatedAt());
		cartItemResponse.setCreatedByUserId(cartItem.getCartItemId());
		cartItemResponse.setProductName(cartItem.getProduct().getProductName());

		if (cartItem.getUpdatedBy() != null) {
			cartItemResponse.setUpdatedByUserId(cartItem.getUpdatedBy().getUserId());
		} else {
			cartItemResponse.setUpdatedByUserId(null); // hoặc set giá trị mặc định
		}
		return cartItemResponse;

	}

// hàm chuyển cart về cartRespose
	private CartResponse cartResponseToCart(Cart cart, CartResponse cartResponse, User userCart) {

		cartResponse.setCartId(cart.getCartId());
		cartResponse.setUserId(userCart.getUserId());
		cartResponse.setTotalAmount(cart.getTotalAmount());
		cartResponse.setItemCount(cart.getItemCount());
		cartResponse.setCreatedAt(cart.getCreatedAt());
		cartResponse.setUpdatedAt(cart.getUpdatedAt());
		List<CartItemResponse> itemResponses = cartItemRepository.findByCart_User(userCart).stream().map(item -> {
			CartItemResponse response = new CartItemResponse();
			return cartItemResponseToCartItem(item, response);
		}).collect(Collectors.toList());
		cartResponse.setItems(itemResponses);
		return cartResponse;
	}

	public CartItemResponse addToCart(String email, Integer idproduct) {
		try {
			User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));

			Products product = productRepository.findById(idproduct)
					.orElseThrow(() -> new RuntimeException("Product not found"));
//		tìm cart theo id user
			Cart cart = cartRepository.findByUser_UserId(user.getUserId()).orElseGet(() -> {
				Cart Cart = new Cart();
				Cart.setUser(user);
				Cart.setItemCount(0);
				Cart.setTotalAmount(BigDecimal.ZERO);
				Cart.setCreatedAt(LocalDateTime.now());
				return cartRepository.save(Cart);
			});
			List<CartItem> listCartsItem = cartItemRepository.findByCart_User(user);

			for (CartItem cartItem : listCartsItem) {

				if (cartItem.getProduct().getProductId() == idproduct) {
					cartItem.setQuantity(cartItem.getQuantity() + 1);
					cartItem.setUpdatedBy(user);
					cartItem.setUpdatedAt(LocalDateTime.now());
					cartItem.setUnitPrice(product.getPrice());

					cartItemRepository.save(cartItem);
//				
					CartItemResponse cartItemResponse = new CartItemResponse();

					return cartItemResponseToCartItem(cartItem, cartItemResponse);
				}

			}
			CartItem cartItemNew = new CartItem();
			cartItemNew.setCart(cart);
			cartItemNew.setProduct(product);
			cartItemNew.setQuantity(1);
			cartItemNew.setUnitPrice(product.getPrice());
			cartItemNew.setDiscountedPrice(product.getDiscountPrice());
			cartItemNew.setCreatedAt(LocalDateTime.now());
			cartItemNew.setCreatedBy(user);

			cartItemRepository.save(cartItemNew);
			CartItemResponse cartItemResponse = new CartItemResponse();

			return cartItemResponseToCartItem(cartItemNew, cartItemResponse);

		} catch (Exception e) {
			e.printStackTrace(); // ✅ In lỗi ra console
			throw new RuntimeException("Lỗi thêm vào giỏ hàng: " + e.getMessage(), e);
		}
	}

//	update số lượng sản phẩm trong giỏ hàng
	public CartItemResponse updateQuantity(String email, CartFrom req) {
		try {
			User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
			;
//		tìm giỏ hàng với cardid và productid
			CartItem cartItemUpdate = cartItemRepository
					.findByCart_CartIdAndProduct_ProductId(req.getCartId(), req.getProductId())
					.orElseThrow(() -> new RuntimeException("cartItem not found"));

			cartItemUpdate.setQuantity(req.getQuantity());

			User userUpdate = userRepository.getById(req.getUserUpdateId());

			if (userUpdate == user) {
				cartItemUpdate.setUpdatedBy(userUpdate);
			}
			cartItemUpdate.setUpdatedAt(LocalDateTime.now());

			cartItemRepository.save(cartItemUpdate);
			CartItemResponse cartItemResponseUpdate = new CartItemResponse();
			return cartItemResponseToCartItem(cartItemUpdate, cartItemResponseUpdate);

		} catch (Exception e) {
			throw new RuntimeException();
		}

	}

// remote sản phẩm
	@Transactional
	public Boolean removeItem(String email, RemoveItemFrom reqFrom) {
		User userRemove = userRepository.getById(reqFrom.getUserRemoteId());

		CartItem cartItemRemove = cartItemRepository
				.findByCart_CartIdAndProduct_ProductId(reqFrom.getCartId(), reqFrom.getProductId())
				.orElseThrow(() -> new RuntimeException("cartItem not found"));
		if (cartItemRemove != null) {
			cartItemRepository.deleteByCart_CartIdAndProduct_ProductId(reqFrom.getCartId(), reqFrom.getProductId());

			return true;
		} else {
			return false;
		}
	}

	@Transactional
	public Boolean clearCart(String email) {
		try {
			Integer userId = userRepository.findByEmail(email).get().getUserId();
			Cart cart_delete = cartRepository.findByUser_UserId(userId)
					.orElseThrow(() -> new RuntimeException("cartItem not found"));

			cartItemRepository.deleteByCart_CartId(cart_delete.getCartId());

			return true;
		} catch (Exception e) {
			return false;
		}

	}

	@Override
	public CartResponse getMyCart(String email) {
		User usingUser = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

		Cart cart = cartRepository.findByUser_UserId(usingUser.getUserId())
				.orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng"));
		CartResponse cartResponse = new CartResponse();

//		chuyển list cartitem về list cartitemrepose
		List<CartItemResponse> itemResponses = cartItemRepository.findByCart_User(usingUser).stream().map(item -> {
			CartItemResponse response = new CartItemResponse();
			return cartItemResponseToCartItem(item, response);
		}).collect(Collectors.toList());

		cartResponse.setItems(itemResponses);
		cartResponse.setCartId(cart.getCartId());

		cartResponse.setUserId(cart.getUser().getUserId());
		cartResponse.setTotalAmount(cart.getTotalAmount());

		cartResponse.setItemCount(cart.getItemCount());
		cartResponse.setCreatedAt(cart.getCreatedAt());
		cartResponse.setUpdatedAt(cart.getUpdatedAt());
		cartResponse.setItems(itemResponses);

		return cartResponse;
	}

	@Override
	public Page getallcartitem(String email, Pageable pageable, String search) {
		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
//		Specification<CartItem> where = null;

//		Specification<CartItem> userSpec = (root, query, criteriaBuilder) -> criteriaBuilder
//				.equal(root.get("cart").get("user"), user);
//
//		Specification<CartItem> where = userSpec;
//		if ((!StringUtils.isEmpty(search))) {
////			CartItemSpecification nameProductSpecification = new CartItemSpecification("product.productName", "LIKE",
////					search);
////			CartItemSpecification nameBranSpecification = new CartItemSpecification("product.brand", "LIKE", search);
////			where = Specification.where(nameProductSpecification).or(nameBranSpecification);
//
////			Specification<CartItem> searchSpec = Specification
////					.where(new CartItemSpecification("product.productName", "LIKE", search))
////					.or(new CartItemSpecification("product.brand", "LIKE", search));
//
//			// SỬ DỤNG DIRECT SPECIFICATION THAY VÌ CartItemSpecification
//			Specification<CartItem> searchSpec = (root, query, criteriaBuilder) -> {
//				var productJoin = root.join("product");
//				Predicate namePredicate = criteriaBuilder.like(productJoin.get("productName"), "%" + search + "%");
//				Predicate brandPredicate = criteriaBuilder.like(productJoin.get("brand"), "%" + search + "%");
//				return criteriaBuilder.or(namePredicate, brandPredicate);
//			};
//
//			where = where.and(searchSpec);
//		}

		Specification<CartItem> spec = Specification.where(CartItemSpecification.build(search))
				.and(CartItemSpecification.hasUser(user));
		Page<CartItem> listcartitem = cartItemRepository.findAll(spec, pageable);
		Page<CartItemResponse> listcartitemresponse = listcartitem.map(new Function<CartItem, CartItemResponse>() {

			@Override
			public CartItemResponse apply(CartItem cartItem) {
				CartItemResponse cartItemResponse = new CartItemResponse();
				cartItemResponse.setCartItemId(cartItem.getCartItemId());
				cartItemResponse.setCartID(cartItem.getCart().getCartId());
				cartItemResponse.setProductID(cartItem.getProduct().getProductId());
				cartItemResponse.setQuantity(cartItem.getQuantity());
				cartItemResponse.setUnitPrice(cartItem.getUnitPrice());
				cartItemResponse.setDiscountedPrice(cartItem.getDiscountedPrice());
				cartItemResponse.setCreatedAt(cartItem.getCreatedAt());
				cartItemResponse.setUpdatedAt(cartItem.getUpdatedAt());
				cartItemResponse.setProductName(cartItem.getProduct().getProductName());
				return cartItemResponse;
			}

		});
		return listcartitemresponse;

	}
}
