package com.asm1.fos_hsf302_gr4.controller;

import com.asm1.fos_hsf302_gr4.dto.form.*;
import com.asm1.fos_hsf302_gr4.dto.response.UserDetail;
import com.asm1.fos_hsf302_gr4.entity.User;
import com.asm1.fos_hsf302_gr4.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {
    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String index() {
        return "redirect:/menu";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return "user/register";
    }
    @PostMapping("/register/save")
    public String save(@ModelAttribute("registerForm") RegisterForm form, Model model) {
        boolean hasError = false;
        if (userService.findByEmail(form.getEmail()) != null) {
            model.addAttribute("errorEmail", "Email đã tồn tại!");
            hasError = true;
        }
        if (hasError) {
            return "user/register";
        }
        userService.registerNewUser(form);
        return "redirect:/login";
    }
    @GetMapping("/login")
    public String goLogin(Model model) {
        model.addAttribute("loginForm", new LoginForm());
        return "user/login";
    }
    @PostMapping("/login/save")
    public String login(@ModelAttribute("loginForm") LoginForm form,
                        HttpSession session,
                        Model model) {
        User user = userService.findByEmail(form.getEmail());
        if (userService.login(form.getEmail(), form.getPassword())) {
            session.setAttribute("user", user);
            if ("MANAGER".equalsIgnoreCase(user.getRole().getRoleName())) {
                return "redirect:/orderprocess/manage";
            } else {
                return "redirect:/menu";
            }
        } else {
            model.addAttribute("error", "Sai tài khoản hoặc mật khẩu");
            return "user/login";
        }
    }
    @GetMapping("/profile")
    public String profile(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        UserDetail detail = userService.toUserDetail(user);
        model.addAttribute("user", detail);
        return "user/profile";
    }

    @GetMapping("/profile/edit")
    public String editProfile(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        UserDetail detail = userService.toUserDetail(user);
        model.addAttribute("user", detail);
        return "user/edit-profile";
    }

    @PostMapping("/profile/save")
    public String save(@ModelAttribute("user") UserDetail form, HttpSession session) {
        User currentUser = (User) session.getAttribute("user");
        userService.updateUserFromDetail(form, currentUser);
        userService.save(currentUser);
        session.setAttribute("user", currentUser);
        return "redirect:/profile";
    }
    // Logout
    // Trong AuthController.java
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

}