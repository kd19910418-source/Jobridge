package com.example.demo.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.demo.form.ApplicationForm;
import com.example.demo.model.ApplicationDetailDto;
import com.example.demo.model.ApplicationListDto;
import com.example.demo.service.ApplicationService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ApplicationController {

	private final ApplicationService service;

	// 申込フォーム表示
	@GetMapping("/application")
	public String getApplication() {

		return "application-form";
	}

	// 申込情報登録
	@PostMapping("/application")
	public String postApplication(
			//入力チェックを実行し、@RequestParamの代わりにformでまとめてパラメータを受け取る
			@Valid @ModelAttribute ApplicationForm form,
			//入力チェックの結果を受け取るために必要
			BindingResult bindingResult) {

		//入力チェックの結果、エラーがあった場合の処理
		if (bindingResult.hasErrors()) {

			//GETに戻るのではなく、同じPOSTリクエストで画面を再表示する
			return "application-form";
		}

		service.registerApplication(form);

		return "application-complete";
	}

	//申込情報一覧表示
	@GetMapping("/application/list")
	public String getApplicationList(Model model) {

		List<ApplicationListDto> list = service.getApplicationList();

		//HTMLに表示できるようにmodelに格納
		model.addAttribute("applicationList", list);

		return "application-list";
	}
	
	
	//申込情報詳細
	@GetMapping("/application/detail/{id}")
	public String getApplicationDetail(@PathVariable Integer id,
			Model model) {
		ApplicationDetailDto dto = service.getApplicationDetail(id);
		model.addAttribute("applicationDetail", dto);
		
		
		return "application-detail";
	}
	
}