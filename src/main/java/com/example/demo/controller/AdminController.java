package com.example.demo.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.demo.form.AdminLoginForm;
import com.example.demo.form.AdminRegisterForm;
import com.example.demo.model.AdminUserDto;
import com.example.demo.service.AdminAuthService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Controller
public class AdminController {

	private final AdminAuthService adminService;

	//管理者登録画面呼び出し
	@GetMapping("/admin/register")
	public String getAdminRegister(Model model) {

		AdminRegisterForm form = new AdminRegisterForm();

		model.addAttribute("adminRegister", form);

		return "admin-register";

	}

	//管理者登録のPOSTを受け取る
	@PostMapping("/admin/register")
	public String postAdminRegistr(
			@Valid @ModelAttribute("adminRegister") AdminRegisterForm form,
			BindingResult bindingResult) {

		if (bindingResult.hasErrors()) {
			return "admin-register";
		}

		if (!form.getPassword().equals(form.getConfirmPassword())) {

			bindingResult.rejectValue(
					"confirmPassword",
					"password.mismatch",
					"パスワードが一致しません");

			return "admin-register";
		}

		try {

			adminService.registerAdmin(form);

			//Service側で発生させた例外をController側で受け取る
		} catch (IllegalArgumentException e) {

			bindingResult.rejectValue(
					//エラーを表示するFormの項目
					"loginId",
					//エラーコード
					"loginId.duplicate",
					//Service側で設定したエラーメッセージ
					e.getMessage());

			return "admin-register";

		}

		return "redirect:/admin/register/complete";
	}

	//管理者登録完了画面
	@GetMapping("/admin/register/complete")
	public String getAdminRegisterComplete() {

		return "admin-register-complete";

	}

	//管理者画面のトップ呼び出し
	@GetMapping("/admin/top")
	public String getAdminTop(
			Model model,
			HttpSession session) {

		AdminUserDto adminUser = (AdminUserDto)session.getAttribute("adminUser");
		
		model.addAttribute("adminUser", adminUser);
		
		return "admin-top";

	}

	//ログイン画面を表示
	@GetMapping("/admin/login")
	public String getAdminLogin(Model model) {

		AdminLoginForm form = new AdminLoginForm();
		model.addAttribute("adminLogin", form);

		return "admin-login";

	}

	//ログイン処理
	@PostMapping("/admin/login")
	public String postAdminLogin(
			@Valid @ModelAttribute("adminLogin") AdminLoginForm form,
			BindingResult bindingResult,
			//ログイン情報を持つためのセッションの準備
			HttpSession session) {

		// 入力チェック
	    if (bindingResult.hasErrors()) {
	        return "admin-login";
	    }
		
		//パスワード認証処理の呼び出し
		AdminUserDto dto = adminService.adminAuth(form.getLoginId(), form.getPassword());

		//IDもしくはパスワード不一致でnullが返ってきた場合
		if (dto == null) {

			bindingResult.rejectValue("loginId", "login.failed", "ID もしくは パスワードが違います");
			return "admin-login";

		}

		//認証成功時、管理者情報をセッションに保存		
		session.setAttribute("adminUser", dto);

		return "redirect:/admin/top";

	}
	
	// 管理者ログアウト確認画面
	@GetMapping("/admin/logout")
	public String getAdminLogoutConfirm() {
	    return "admin-logout-confirm";
	}

	//管理者ログアウト実行
	@PostMapping("/admin/logout")
	public String postAdminLogout(HttpSession session) {

		//セッションを破棄
		session.invalidate();

		return "redirect:/admin/login";

	}

}
