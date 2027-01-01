package com.ai.internhub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度为 3-50 个字符")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 50, message = "密码至少 6 位")
    private String password;

    private String nickname;

    @Email(message = "邮箱格式不正确")
    private String email;

    /** 只能注册学生或企业，管理员账号不开放注册 */
    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "STUDENT|COMPANY", message = "角色只能是 STUDENT 或 COMPANY")
    private String role;
}
