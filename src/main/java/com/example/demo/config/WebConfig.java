package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 設定。
 * <p>
 * 管理者認可インターセプタ（{@link AdminAuthInterceptor}）を {@code /admin/**} にのみ適用する。
 * ユーザー側のURLには一切インターセプタを適用しないため、ユーザー側機能には影響しない。
 * </p>
 *
 * @author 管理者統合担当
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

	private final AdminAuthInterceptor adminAuthInterceptor;

	public WebConfig(AdminAuthInterceptor adminAuthInterceptor) {
		this.adminAuthInterceptor = adminAuthInterceptor;
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(adminAuthInterceptor)
				.addPathPatterns("/admin/**");
	}
}
