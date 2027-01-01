package com.ai.internhub.controller;

import com.ai.internhub.common.Result;
import com.ai.internhub.dto.CompanyRequest;
import com.ai.internhub.dto.CompanyVO;
import com.ai.internhub.security.SecurityUtil;
import com.ai.internhub.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/company")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @PreAuthorize("hasRole('COMPANY')")
    @PostMapping
    public Result<CompanyVO> create(@Valid @RequestBody CompanyRequest request) {
        return Result.success(companyService.create(SecurityUtil.currentUser(), request));
    }

    @PreAuthorize("hasRole('COMPANY')")
    @PutMapping
    public Result<CompanyVO> update(@Valid @RequestBody CompanyRequest request) {
        return Result.success(companyService.update(SecurityUtil.currentUser(), request));
    }

    @PreAuthorize("hasRole('COMPANY')")
    @GetMapping("/me")
    public Result<CompanyVO> myCompany() {
        return Result.success(companyService.myCompany(SecurityUtil.currentUser()));
    }

    /** 公开查看企业资料 */
    @GetMapping("/{id}")
    public Result<CompanyVO> detail(@PathVariable Long id) {
        return Result.success(companyService.detail(id));
    }
}
