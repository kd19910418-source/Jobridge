package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.demo.form.ApplicationForm;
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
			@ModelAttribute ApplicationForm form) {

		service.registerApplication(form);

		return "application-complete";
	}
}