package com.ai.internhub.service;

import com.ai.internhub.common.BusinessException;
import com.ai.internhub.dto.ResumeVO;
import com.ai.internhub.entity.Company;
import com.ai.internhub.entity.Job;
import com.ai.internhub.entity.JobApplication;
import com.ai.internhub.entity.Resume;
import com.ai.internhub.enums.Role;
import com.ai.internhub.mapper.CompanyMapper;
import com.ai.internhub.mapper.JobApplicationMapper;
import com.ai.internhub.mapper.JobMapper;
import com.ai.internhub.mapper.ResumeMapper;
import com.ai.internhub.security.LoginUser;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

/**
 * 简历业务：文件存本地磁盘（uploads/用户id/随机名.pdf），数据库只存路径。
 * 随机文件名避免重名覆盖，也避免用原始文件名拼路径带来的目录穿越风险。
 */
@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeMapper resumeMapper;
    private final JobApplicationMapper applicationMapper;
    private final JobMapper jobMapper;
    private final CompanyMapper companyMapper;

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    public ResumeVO upload(LoginUser loginUser, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw BusinessException.badRequest("请选择要上传的简历文件");
        }
        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        boolean isPdf = originalName.toLowerCase().endsWith(".pdf")
                && "application/pdf".equals(file.getContentType());
        if (!isPdf) {
            throw BusinessException.badRequest("简历只支持 PDF 格式");
        }
        // 大小限制在 application.yml 的 multipart 配置里（5MB），超限由全局异常处理
        try {
            Path dir = Path.of(uploadDir, String.valueOf(loginUser.getUserId()));
            Files.createDirectories(dir);
            Path target = dir.resolve(UUID.randomUUID() + ".pdf");
            file.transferTo(target);

            Resume resume = new Resume();
            resume.setUserId(loginUser.getUserId());
            resume.setFileName(originalName);
            resume.setFilePath(target.toString());
            resumeMapper.insert(resume);
            return ResumeVO.from(resume);
        } catch (IOException e) {
            throw new BusinessException(500, "简历保存失败，请稍后重试");
        }
    }

    public List<ResumeVO> myResumes(LoginUser loginUser) {
        return resumeMapper.selectList(new LambdaQueryWrapper<Resume>()
                        .eq(Resume::getUserId, loginUser.getUserId())
                        .orderByDesc(Resume::getCreatedAt))
                .stream().map(ResumeVO::from).toList();
    }

    public void delete(LoginUser loginUser, Long id) {
        Resume resume = requireResume(id);
        if (!resume.getUserId().equals(loginUser.getUserId())) {
            throw BusinessException.forbidden("只能删除自己的简历");
        }
        resumeMapper.deleteById(id); // 逻辑删除
        try {
            Files.deleteIfExists(Path.of(resume.getFilePath()));
        } catch (IOException ignored) {
            // 文件删不掉不影响主流程，记录已逻辑删除即可
        }
    }

    /**
     * 下载权限：简历主人、管理员，或收到过这份简历投递的企业。
     * 返回文件资源 + 原始文件名，Controller 负责拼响应头。
     */
    public DownloadFile download(LoginUser loginUser, Long id) {
        Resume resume = requireResume(id);
        boolean allowed = resume.getUserId().equals(loginUser.getUserId())
                || loginUser.getRole() == Role.ADMIN
                || (loginUser.getRole() == Role.COMPANY && companyReceivedResume(loginUser, id));
        if (!allowed) {
            throw BusinessException.forbidden("没有权限下载这份简历");
        }
        Path path = Path.of(resume.getFilePath());
        if (!Files.exists(path)) {
            throw BusinessException.notFound("简历文件不存在");
        }
        return new DownloadFile(new FileSystemResource(path), resume.getFileName());
    }

    public Resume requireResume(Long id) {
        Resume resume = resumeMapper.selectById(id);
        if (resume == null) {
            throw BusinessException.notFound("简历不存在");
        }
        return resume;
    }

    private boolean companyReceivedResume(LoginUser loginUser, Long resumeId) {
        Company company = companyMapper.selectOne(
                new LambdaQueryWrapper<Company>().eq(Company::getUserId, loginUser.getUserId()));
        if (company == null) {
            return false;
        }
        List<JobApplication> applications = applicationMapper.selectList(
                new LambdaQueryWrapper<JobApplication>().eq(JobApplication::getResumeId, resumeId));
        for (JobApplication application : applications) {
            Job job = jobMapper.selectById(application.getJobId());
            if (job != null && company.getId().equals(job.getCompanyId())) {
                return true;
            }
        }
        return false;
    }

    public record DownloadFile(Resource resource, String fileName) {
    }
}
