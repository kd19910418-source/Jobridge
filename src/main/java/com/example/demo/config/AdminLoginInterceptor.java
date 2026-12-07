package com.example.demo.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

//管理者ログインしているかの確認をインターセプトでまとめる
//@Component : 汎用的なクラスをBeanとして登録
@Component
public class AdminLoginInterceptor implements HandlerInterceptor {
	
	//preHandeleで、コントローラーで処理を実行する前に割り込み、共通の処理を実行
	@Override
	public boolean preHandle(
			HttpServletRequest request,
			HttpServletResponse response,
			Object handler) throws Exception {
		
		//getSession(false)：既存のセッションを取得する。なければ新しく作らず null を返す
		HttpSession session = request.getSession(false);
		
		if(session == null || session.getAttribute("adminUser") == null) {
			
			response.sendRedirect("/admin/login");
			return false;
			
		}
		
		return true;
	}
	

}
