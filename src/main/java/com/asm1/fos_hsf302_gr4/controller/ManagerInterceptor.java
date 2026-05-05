package com.asm1.fos_hsf302_gr4.controller;

import com.asm1.fos_hsf302_gr4.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ManagerInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        if (session != null) {
            User user = (User) session.getAttribute("user");
            if (user != null && "MANAGER".equalsIgnoreCase(user.getRole().getRoleName())) {
                return true; // cho phép
            }
        }
        response.sendRedirect("/login"); // chặn nếu không phải MANAGER
        return false;
    }
}
