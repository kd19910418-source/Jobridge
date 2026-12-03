package com.example.demo.service;

import java.sql.SQLException;

import org.springframework.stereotype.Service;

import com.example.demo.dao.AdminUserDao;
import com.example.demo.model.AdminUserDto;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class AdminAuthService {

	private final AdminUserDao dao;
	
	public AdminUserDto findByLoginId(String loginId) {
		
		try {
			
			AdminUserDto dto = dao.findByLoginId(loginId);
			
			return dto;
			
		} catch (SQLException e) {
			
			throw new IllegalStateException("検索に失敗しました", e);
		}
		
		
	}
	
}
