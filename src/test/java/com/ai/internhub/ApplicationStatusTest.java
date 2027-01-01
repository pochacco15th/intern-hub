package com.ai.internhub;

import com.ai.internhub.enums.ApplicationStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 投递状态机单元测试：不依赖数据库，纯逻辑验证 */
class ApplicationStatusTest {

    @Test
    void normalFlowIsAllowed() {
        assertTrue(ApplicationStatus.APPLIED.canTransitionTo(ApplicationStatus.VIEWED));
        assertTrue(ApplicationStatus.VIEWED.canTransitionTo(ApplicationStatus.INTERVIEW));
        assertTrue(ApplicationStatus.INTERVIEW.canTransitionTo(ApplicationStatus.OFFER));
    }

    @Test
    void rejectIsAllowedBeforeTerminal() {
        assertTrue(ApplicationStatus.APPLIED.canTransitionTo(ApplicationStatus.REJECTED));
        assertTrue(ApplicationStatus.VIEWED.canTransitionTo(ApplicationStatus.REJECTED));
        assertTrue(ApplicationStatus.INTERVIEW.canTransitionTo(ApplicationStatus.REJECTED));
    }

    @Test
    void skippingStepsIsNotAllowed() {
        // 不能跳过中间步骤直接发 Offer
        assertFalse(ApplicationStatus.APPLIED.canTransitionTo(ApplicationStatus.INTERVIEW));
        assertFalse(ApplicationStatus.APPLIED.canTransitionTo(ApplicationStatus.OFFER));
        assertFalse(ApplicationStatus.VIEWED.canTransitionTo(ApplicationStatus.OFFER));
    }

    @Test
    void terminalStatesCannotChange() {
        for (ApplicationStatus target : ApplicationStatus.values()) {
            assertFalse(ApplicationStatus.OFFER.canTransitionTo(target));
            assertFalse(ApplicationStatus.REJECTED.canTransitionTo(target));
            assertFalse(ApplicationStatus.WITHDRAWN.canTransitionTo(target));
        }
        assertTrue(ApplicationStatus.OFFER.isTerminal());
        assertTrue(ApplicationStatus.REJECTED.isTerminal());
        assertFalse(ApplicationStatus.APPLIED.isTerminal());
    }

    @Test
    void backwardsIsNotAllowed() {
        assertFalse(ApplicationStatus.INTERVIEW.canTransitionTo(ApplicationStatus.VIEWED));
        assertFalse(ApplicationStatus.VIEWED.canTransitionTo(ApplicationStatus.APPLIED));
    }
}
