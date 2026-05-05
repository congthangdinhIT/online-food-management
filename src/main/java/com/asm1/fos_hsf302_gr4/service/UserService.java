package com.asm1.fos_hsf302_gr4.service;

import com.asm1.fos_hsf302_gr4.dto.form.RegisterForm;
import com.asm1.fos_hsf302_gr4.dto.response.UserDetail;
import com.asm1.fos_hsf302_gr4.entity.User;

public interface UserService {
    User findByEmail(String email);
    //Login
    boolean login(String email, String password);
    // Save
    void save(User user);
    //
    User registerNewUser(RegisterForm form);
    //
    UserDetail toUserDetail(User user);
    //
    void updateUserFromDetail(UserDetail dto, User user);
    //
}