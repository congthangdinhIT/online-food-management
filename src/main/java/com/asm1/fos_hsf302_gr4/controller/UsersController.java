package com.asm1.fos_hsf302_gr4.controller;

import org.springframework.data.domain.Sort;
import org.springframework.ui.Model;
import com.asm1.fos_hsf302_gr4.entity.User;
import com.asm1.fos_hsf302_gr4.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/users/list")
public class UsersController {
    @Autowired
    private UserRepository userRepo;
    @GetMapping
    public String listUsers(Model model,
                            @RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "5") int size,
                            @RequestParam(defaultValue = "id") String sortField,
                            @RequestParam(defaultValue = "asc") String sortDir,
                            @RequestParam(required = false) String field,
                            @RequestParam(required = false) String keyword){
        Sort sort = sortDir.equals("asc") ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();

        Pageable pageable = PageRequest.of(page - 1, size, sort);
        Page<User> userPage;

        if (keyword != null && !keyword.isEmpty()) {
            switch (field) {
                case "fullName":
                    userPage = userRepo.findByFullNameContaining(keyword, pageable);
                    break;
                case "email":
                    userPage = userRepo.findByEmailContaining(keyword, pageable);
                    break;
                case "phone":
                    userPage = userRepo.findByPhoneContaining(keyword, pageable);
                    break;
                default:
                    userPage = userRepo.findAll(pageable);
            }
        } else {
            userPage = userRepo.findAll(pageable);
        }


        model.addAttribute("users", userPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", userPage.getTotalPages());

        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");

//        model.addAttribute("users", userRepo.findAll());

        return "manager/users-list"; // trang hiển thị danh sách
    }

    // Xem chi tiết user theo id
    @GetMapping("/view/{id}")
    public String viewUser(@PathVariable Long id, Model model) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user Id:" + id));
        model.addAttribute("user", user);
        return "user/profile"; // trang chi tiết
    }

    // Sửa user theo id
    @GetMapping("/edit/{id}")
    public String editUser(@PathVariable Long id, Model model) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user Id:" + id));
        model.addAttribute("user", user);
        return "user/edit-profile"; // trang edit
    }

    // Lưu user sau khi edit
    @PostMapping("/save")
    public String saveUser(@ModelAttribute User user) {
        userRepo.save(user);
        return "redirect:/users/list"; // quay lại danh sách
    }


}
