package com.example.ekitap.service;

import com.example.ekitap.entity.User;

public interface UserService {

    User registerUser(User user);

    User findByEmail(String email);
}
