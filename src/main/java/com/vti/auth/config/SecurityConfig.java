package com.vti.auth.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.vti.auth.filter.JwtAuthenticationFilter;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {
	private final JwtAuthenticationFilter jwtFilter;
	private final JwtAuthEntryPoint authEntryPoint;

	public SecurityConfig(JwtAuthenticationFilter jwtFilter, JwtAuthEntryPoint authEntryPoint) {
		this.jwtFilter = jwtFilter;
		this.authEntryPoint = authEntryPoint;
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
				// ❌ Tắt CSRF để không bị lỗi khi gọi POST bằng Postman
				.csrf(csrf -> csrf.disable())
				// ❌ Không dùng session trong JWT
				.sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				// ⚠️ Cấu hình xử lý lỗi 401
				.exceptionHandling(ex -> ex.authenticationEntryPoint(authEntryPoint))
				// ✅ Cho phép các endpoint public
				.authorizeHttpRequests(auth -> auth.requestMatchers("/auth/**", "/error").permitAll()
//						.requestMatchers("/cart/**").permitAll()
						.requestMatchers("/api/menu-items", "/error").permitAll()
						.requestMatchers("/api/products/**", "/error").permitAll()
						.requestMatchers("/product_attribute/**").authenticated()
						.requestMatchers("/api/categories", "/error").permitAll().requestMatchers("/api/admin/**")
						.hasRole("ADMIN")
//						.requestMatchers("/customer/**").hasRole("CUSTOMER")
						.requestMatchers("/staff/**").hasRole("STAFF").requestMatchers("/admin/**").hasRole("ADMIN")
//						.requestMatchers("/api/customers**").hasRole("CUSTOMER")
						.anyRequest().authenticated())
				// ✅ Thêm JWT filter trước UsernamePasswordAuthenticationFilter
				.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
//						.anyRequest().permitAll());
		return http.build();
	}

//	 
	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration config = new CorsConfiguration();
		config.setAllowedOrigins(List.of("http://localhost:3000", "http://127.0.0.1:5500")); // FE được phép gọi
		config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")); // method hợp lệ (thêm
																								// PATCH)
		config.setAllowedHeaders(List.of("*")); // cho phép tất cả header
		config.setAllowCredentials(true); // cho phép gửi cookie/token kèm

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config); // áp dụng cho tất cả endpoint
		return source;
	}

}
