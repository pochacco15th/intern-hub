package com.ai.internhub.controller;

import com.ai.internhub.common.Result;
import com.ai.internhub.dto.ResumeVO;
import com.ai.internhub.security.SecurityUtil;
import com.ai.internhub.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    /** 上传简历（PDF，最大 5MB）：form-data，字段名 file */
    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping
    public Result<ResumeVO> upload(@RequestParam("file") MultipartFile file) {
        return Result.success(resumeService.upload(SecurityUtil.currentUser(), file));
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping
    public Result<List<ResumeVO>> myResumes() {
        return Result.success(resumeService.myResumes(SecurityUtil.currentUser()));
    }

    @PreAuthorize("hasRole('STUDENT')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resumeService.delete(SecurityUtil.currentUser(), id);
        return Result.success();
    }

    /** 下载简历：本人、管理员、收到投递的企业可下载 */
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        ResumeService.DownloadFile file = resumeService.download(SecurityUtil.currentUser(), id);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(file.fileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(file.resource());
    }
}
