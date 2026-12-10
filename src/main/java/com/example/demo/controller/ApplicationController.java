package com.example.demo.controller;

import java.util.List;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.form.ApplicationEditForm;
import com.example.demo.form.ApplicationForm;
import com.example.demo.model.ApplicationDetailDto;
import com.example.demo.model.ApplicationListDto;
import com.example.demo.model.ServiceUsage;
import com.example.demo.service.ApplicationService;
import com.example.demo.service.ServiceUsageService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ApplicationController {

	private final ApplicationService service;
	private final ServiceUsageService serviceUsageService;

	// 申込フォーム表示
	@GetMapping("/application")
	public String getApplication(Model model) {

		model.addAttribute("applicationForm", new ApplicationForm());
		
		return "application-form";
	}

	// 申込情報登録
	@PostMapping("/application")
	public String postApplication(
			//入力チェックを実行し、@RequestParamの代わりにformでまとめてパラメータを受け取る
			@Valid @ModelAttribute("applicationForm") ApplicationForm form,
			//入力チェックの結果を受け取るために必要
			BindingResult bindingResult) {

		//入力チェックの結果、エラーがあった場合の処理
		if (bindingResult.hasErrors()) {

			return "application-form";
		}

		service.registerApplication(form);

		return "application-complete";
	}

	// 申込情報一覧表示・検索
	@GetMapping("/application/list")
	public String getApplicationList(
	        @RequestParam(required = false) String name,
	        @RequestParam(required = false) String requestType,
	        @RequestParam(required = false) String status,
	        Model model) {

	    // 検索条件に応じて申込リストを取得
	    List<ApplicationListDto> list =
	            service.getApplicationList(name, requestType, status);

	    // HTMLに表示するデータをModelに格納
	    model.addAttribute("applicationList", list);

	    // 検索条件も画面に渡す
	    model.addAttribute("name", name);
	    model.addAttribute("requestType", requestType);
	    model.addAttribute("status", status);

	    return "application-list";
	}
	
	
	//申込情報詳細
	@GetMapping("/application/detail/{id}")
	public String getApplicationDetail(
			@PathVariable Integer id,
			Model model
			) {
		
		ApplicationDetailDto dto = service.getApplicationDetail(id);
		model.addAttribute("applicationDetail", dto);
		
		 // 申込者の利用履歴を取得
	    List<ServiceUsage> usageList =
	            serviceUsageService.getServiceUsages(dto.getApplicantId());
	    model.addAttribute("serviceUsageList", usageList);
		
		return "application-detail";
	}
	
	
	//申込情報編集画面表示
	@GetMapping("/application/edit/{id}")
	public String getApplicationEdit(
			@PathVariable Integer id,
			Model model,
			HttpSession session) {
		
		 // ログイン状態の確認
	    if (session.getAttribute("adminUser") == null) {
	        return "redirect:/admin/login";
	    }
		
		ApplicationDetailDto dto = service.getApplicationDetail(id);
		
		//分かりやすくするため、Edit用のformに詰め替え
		 ApplicationEditForm form = new ApplicationEditForm();

		    // 申込者情報
		    form.setApplicantId(dto.getApplicantId());
		    form.setNameSei(dto.getNameSei());
		    form.setNameMei(dto.getNameMei());
		    form.setNameSeiKana(dto.getNameSeiKana());
		    form.setNameMeiKana(dto.getNameMeiKana());
		    form.setPhone(dto.getPhone());
		    form.setEmail(dto.getEmail());
		    form.setAddress(dto.getAddress());
		    form.setBirthDate(dto.getBirthDate());
		    form.setDisabilityDetails(dto.getDisabilityDetails());
		    form.setHasDisabilityCertificate(dto.getHasDisabilityCertificate());

		    // 申込情報
		    form.setApplicationId(dto.getApplicationId());
		    form.setRequestType(dto.getRequestType());
		    form.setMessage(dto.getMessage());
		    form.setVisitDatetime(dto.getVisitDateTime());
		    form.setStatus(dto.getStatus());

		    model.addAttribute("applicationEdit", form);
		    
	
		return "application-edit";
	}
	
	
	//申込情報の変更を確定させる
	@PostMapping("/application/edit")
	public String postApplicationEdit(
			@Valid @ModelAttribute("applicationEdit") ApplicationEditForm form,
			BindingResult bindingResult
			) {
		
		
		
		if(bindingResult.hasErrors()) {
			return "application-edit";
		}
		
		service.updateApplication(form);
		
		
		return "redirect:/application/detail/" + form.getApplicationId();
	}
	
	
	// 申込情報削除確認画面
	@GetMapping("/application/delete/{id}")
	public String getApplicationDelete(
	        @PathVariable Integer id,
	        Model model) {

	    ApplicationDetailDto dto = service.getApplicationDetail(id);
	    model.addAttribute("applicationDetail", dto);

	    return "application-delete-confirm";
	}


	// 申込情報削除実行
	@PostMapping("/application/delete/{id}")
	public String postApplicationDelete(
	        @PathVariable Integer id) {

	    service.deleteApplication(id);

	    return "redirect:/application/list";
	}
	
	
}