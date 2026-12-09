package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import lombok.RequiredArgsConstructor;

//@Configuration は、このクラスがSpringの設定クラスであることをSpringに知らせるアノテーション
//Spring MVCの設定をカスタマイズするためのインターフェース
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

	private final AdminLoginInterceptor adminLoginiInterceptor;
	
	//Interceptorを登録するためのメソッド
	//InterceptorRegistry : Interceptorを登録・管理するためのクラス
	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		
		//Interceptorを適用するURLを指定
		//addPathPatterns() で指定したURLに対しては、GET・POSTなどのHTTPメソッドに関係なくInterceptorが適用される
		registry.addInterceptor(adminLoginiInterceptor).addPathPatterns(
				"/application/list",
		        "/application/detail/**",
		        "/application/edit/**",
		        "/application/delete/**",
		        "/service-usage/register",
		        "/admin/logout",
		        "/admin/top",
		        "/admin/register",
		        "/admin/register/**"
				);
	}
	
}
