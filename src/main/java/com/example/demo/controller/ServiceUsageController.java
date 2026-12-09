package com.example.demo.controller;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.form.ServiceUsageForm;
import com.example.demo.model.ServiceUsage;
import com.example.demo.service.ServiceUsageService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ServiceUsageController {
	
	private final ServiceUsageService service;

	@GetMapping("/service-usage/register")
	public String showRegisterForm(
	        @RequestParam Integer applicantId,
	        @RequestParam Integer applicationId,
	        Model model) {

	    ServiceUsageForm form = new ServiceUsageForm();
	    form.setApplicantId(applicantId);
	    form.setApplicationId(applicationId);

	    model.addAttribute("serviceUsageForm", form);

	    return "service-usage-form";
	}
    
    
	@PostMapping("/service-usage/register")
	public String registerServiceUsage(
	        @Valid @ModelAttribute ServiceUsageForm form,
	        BindingResult bindingResult) {

	    if (bindingResult.hasErrors()) {
	        return "service-usage-form";
	    }

	    ServiceUsage usage = new ServiceUsage();
	    usage.setApplicantId(form.getApplicantId());
	    usage.setUsageStartDate(form.getUsageStartDate());
	    usage.setUsageEndDate(form.getUsageEndDate());

	    service.registerServiceUsage(usage);

	    return "redirect:/application/detail/" + form.getApplicationId();
	}
	
	
	// 利用履歴IDから利用履歴を取得して編集画面を表示
	@GetMapping("/service-usage/edit/{id}")
	public String showEditForm(
	        @PathVariable Integer id,
	        @RequestParam Integer applicationId,
	        Model model) {

	    ServiceUsage usage = service.getServiceUsage(id);

	    ServiceUsageForm form = new ServiceUsageForm();
	    form.setUsageId(usage.getUsageId());
	    form.setApplicantId(usage.getApplicantId());
	    form.setApplicationId(applicationId);
	    form.setUsageStartDate(usage.getUsageStartDate());
	    form.setUsageEndDate(usage.getUsageEndDate());

	    model.addAttribute("serviceUsageForm", form);

	    return "service-usage-edit";
	}
	
	
	// 利用履歴を更新
	@PostMapping("/service-usage/edit")
	public String updateServiceUsage(
	        @ModelAttribute ServiceUsageForm form) {

	    ServiceUsage usage = new ServiceUsage();
	    usage.setUsageId(form.getUsageId());
	    usage.setApplicantId(form.getApplicantId());
	    usage.setUsageStartDate(form.getUsageStartDate());
	    usage.setUsageEndDate(form.getUsageEndDate());

	    service.updateServiceUsage(usage);

	    return "redirect:/application/detail/" + form.getApplicationId();
	}
	
	
	// 利用履歴IDから利用履歴を削除
	@PostMapping("/service-usage/delete/{id}")
	public String deleteServiceUsage(
	        @PathVariable Integer id,
	        @RequestParam Integer applicationId) {

	    service.deleteServiceUsage(id);

	    return "redirect:/application/detail/" + applicationId;
	}
	
}
