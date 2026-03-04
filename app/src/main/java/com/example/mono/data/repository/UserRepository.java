package com.example.mono.data.repository;

import com.example.mono.data.local.dao.UserDao;
import com.example.mono.data.model.User;

import java.util.List;

public class UserRepository {

    private final UserDao userDao;

    public UserRepository(UserDao userDao) {
        this.userDao = userDao;
    }

    public long registerUser(User user) {
        // Kiểm tra xem email đã tồn tại chưa
        if (userDao.findByEmail(user.getEmail()) != null) {
            return -2; // Trả về mã lỗi cho email trùng lặp
        }
        return userDao.insertUser(user);
    }

    public User loginUser(String email, String password) {
        User user = userDao.findByEmail(email);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public List<User> getAllUsers() {
        return userDao.getAllUsers();
    }

    public void updateUser(User user) {
        userDao.updateUser(user);
    }

    public User getUserById(long userId) {
        return userDao.getUserById(userId);
    }
}

