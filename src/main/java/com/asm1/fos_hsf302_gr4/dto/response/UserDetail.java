package com.asm1.fos_hsf302_gr4.dto.response;

import com.asm1.fos_hsf302_gr4.entity.Role;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Getter
@Accessors(fluent = false)
public class UserDetail {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private Boolean isActive;
    private String createdAt;
    private Role role;

}