package com.demo.dao;

import com.demo.model.User;

public interface UserDao {

	User findByEmail(String email) throws Exception;

	boolean register(User user) throws Exception;
}