package com.ai.internhub.security;

import com.ai.internhub.entity.SysUser;
import com.ai.internhub.mapper.SysUserMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * JWT 认证过滤器：每个请求先经过这里。
 * 带了 Authorization: Bearer <token> 就验签，并查一次数据库确认账号没被禁用，
 * 然后把 LoginUser 和角色权限放进 SecurityContext，后面的 @PreAuthorize 才能判断。
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final SysUserMapper sysUserMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            // 没带 token：放行，后续由 Security 规则决定这个接口是否允许匿名访问
            filterChain.doFilter(request, response);
            return;
        }
        try {
            LoginUser loginUser = jwtUtil.parseToken(header.substring(7));
            SysUser user = sysUserMapper.selectById(loginUser.getUserId());
            if (user == null || user.getStatus() == null || user.getStatus() == 0) {
                writeError(response, 403, "账号已被禁用");
                return;
            }
            var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + loginUser.getRole().name()));
            var authentication = new UsernamePasswordAuthenticationToken(loginUser, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            writeError(response, 401, "登录已过期或 token 无效，请重新登录");
        }
    }

    private void writeError(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(code);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(),
                Map.of("code", code, "message", message, "data", ""));
    }
}
