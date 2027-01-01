package com.ai.internhub.service;

import com.ai.internhub.common.BusinessException;
import com.ai.internhub.dto.CompanyRequest;
import com.ai.internhub.dto.CompanyVO;
import com.ai.internhub.entity.Company;
import com.ai.internhub.mapper.CompanyMapper;
import com.ai.internhub.security.LoginUser;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 企业资料业务：一个企业账号只能有一份资料 */
@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyMapper companyMapper;

    public CompanyVO create(LoginUser loginUser, CompanyRequest request) {
        if (findByUserId(loginUser.getUserId()) != null) {
            throw BusinessException.conflict("企业资料已存在，请直接修改");
        }
        Company company = new Company();
        company.setUserId(loginUser.getUserId());
        copy(request, company);
        companyMapper.insert(company);
        return CompanyVO.from(company);
    }

    public CompanyVO update(LoginUser loginUser, CompanyRequest request) {
        Company company = requireOwnCompany(loginUser);
        copy(request, company);
        companyMapper.updateById(company);
        return CompanyVO.from(company);
    }

    public CompanyVO myCompany(LoginUser loginUser) {
        return CompanyVO.from(requireOwnCompany(loginUser));
    }

    public CompanyVO detail(Long id) {
        Company company = companyMapper.selectById(id);
        if (company == null) {
            throw BusinessException.notFound("企业不存在");
        }
        return CompanyVO.from(company);
    }

    /** 发岗位、看投递前都要先拿到自己的企业，没有就提示先完善资料 */
    public Company requireOwnCompany(LoginUser loginUser) {
        Company company = findByUserId(loginUser.getUserId());
        if (company == null) {
            throw BusinessException.badRequest("请先完善企业资料");
        }
        return company;
    }

    private Company findByUserId(Long userId) {
        return companyMapper.selectOne(
                new LambdaQueryWrapper<Company>().eq(Company::getUserId, userId));
    }

    private void copy(CompanyRequest request, Company company) {
        company.setName(request.getName());
        company.setIndustry(request.getIndustry());
        company.setCity(request.getCity());
        company.setDescription(request.getDescription());
    }
}
