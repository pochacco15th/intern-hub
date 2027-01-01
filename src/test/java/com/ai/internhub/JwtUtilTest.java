package com.ai.internhub;

import com.ai.internhub.enums.Role;
import com.ai.internhub.security.JwtUtil;
import com.ai.internhub.security.LoginUser;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** JWT 生成与解析单元测试 */
class JwtUtilTest {

    private final JwtUtil jwtUtil = new JwtUtil(
            "test-secret-key-for-unit-test-only-123456", 24);

    @Test
    void generateAndParseRoundTrip() {
        String token = jwtUtil.generateToken(42L, "zhangsan", Role.STUDENT);
        LoginUser parsed = jwtUtil.parseToken(token);
        assertEquals(42L, parsed.getUserId());
        assertEquals("zhangsan", parsed.getUsername());
        assertEquals(Role.STUDENT, parsed.getRole());
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = jwtUtil.generateToken(1L, "lisi", Role.COMPANY);
        // 篡改 token 最后一个字符，验签应该失败
        String tampered = token.substring(0, token.length() - 1)
                + (token.endsWith("a") ? "b" : "a");
        assertThrows(JwtException.class, () -> jwtUtil.parseToken(tampered));
    }

    @Test
    void tokenFromAnotherSecretIsRejected() {
        JwtUtil other = new JwtUtil("another-secret-key-completely-different-99", 24);
        String token = other.generateToken(1L, "wangwu", Role.ADMIN);
        assertThrows(JwtException.class, () -> jwtUtil.parseToken(token));
    }
}
