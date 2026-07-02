package com.service;

import java.util.List;

import com.entity.User;

public interface UserService {

	User saveUser(User user);

	User updateUser(User user);

	void deleteUser(Long id);

	User getUserById(Long id);

	List<User> getAllUsers();
	
	User authenticate(String email, String password);
}
