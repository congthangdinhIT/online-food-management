package com.asm1.fos_hsf302_gr4.service.impl;

import com.asm1.fos_hsf302_gr4.dto.form.RegisterForm;
import com.asm1.fos_hsf302_gr4.dto.response.UserDetail;
import com.asm1.fos_hsf302_gr4.entity.Role;
import com.asm1.fos_hsf302_gr4.entity.User;

import com.asm1.fos_hsf302_gr4.repository.UserRepository;
import com.asm1.fos_hsf302_gr4.service.UserService;
import com.asm1.fos_hsf302_gr4.utility.AuthUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepo;
    private final int KEY = 4;
    @Override
    public User findByEmail(String email) {
        return userRepo.findByEmail(email);
    }
    @Override
    public boolean login(String email, String password) {
        User user = userRepo.findByEmail(email);
        if(user==null) {
            return false;
        }
//        return user.getPassword().equals(password);
        String encodedInput = AuthUtils.encoding(password, KEY);
        return encodedInput.equals(user.getPassword());
    }
    @Override
    public void save(User user) {
//        user.setPassword(user.getPassword());
        user.setPassword(AuthUtils.encoding(user.getPassword(), KEY));
        userRepo.save(user);
    }
    @Override
    public User registerNewUser(RegisterForm form) {
        User user = new User();
        user.setFullName(form.getFirstName() + " " + form.getLastName());
        user.setEmail(form.getEmail());
//        user.setPassword(user.getPassword());
        user.setPassword(AuthUtils.encoding(form.getPassword(), KEY));
        user.setIsActive(true);
        Role role = new Role();
        role.setId(1L);
        user.setRole(role);
        return userRepo.save(user);
    }
    @Override
    public UserDetail toUserDetail(User user) {
        UserDetail dto = new UserDetail();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setIsActive(user.getIsActive());
        dto.setCreatedAt(user.getCreatedAt().toString());
        dto.setRole(user.getRole());
        return dto;
    }

    @Override
    public void updateUserFromDetail(UserDetail dto, User user) {
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setIsActive(dto.getIsActive());
    }
}