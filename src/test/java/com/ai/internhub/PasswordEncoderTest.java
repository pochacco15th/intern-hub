package com.ai.internhub;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** BCrypt 密码加密单元测试（同时验证 init.sql 里管理员哈希能匹配 admin123） */
class PasswordEncoderTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    @Test
    void encodeAndMatch() {
        String hash = encoder.encode("my-password");
        assertNotEquals("my-password", hash);
        assertTrue(encoder.matches("my-password", hash));
        assertFalse(encoder.matches("wrong-password", hash));
    }

    @Test
    void samePasswordProducesDifferentHashEachTime() {
        // BCrypt 自带随机盐：同一密码两次加密结果不同，但都能校验通过
        String hash1 = encoder.encode("same-password");
        String hash2 = encoder.encode("same-password");
        assertNotEquals(hash1, hash2);
        assertTrue(encoder.matches("same-password", hash1));
        assertTrue(encoder.matches("same-password", hash2));
    }

    @Test
    void adminSeedHashMatchesAdmin123() {
        // 与 sql/init.sql 中预置管理员的哈希保持一致
        String seedHash = "$2b$10$mUBEeuhS8.G86jwxi2XJNuzfCZ3mRZvIwM3lYvffA95Po3BeuPyOm";
        assertTrue(encoder.matches("admin123", seedHash));
    }
}
