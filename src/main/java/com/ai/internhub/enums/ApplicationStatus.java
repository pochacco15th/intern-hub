package com.ai.internhub.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * 投递状态机：定义每个状态能流转到哪些状态。
 * APPLIED -> VIEWED -> INTERVIEW -> OFFER / REJECTED
 * 任意未终态都可以被拒绝；OFFER、REJECTED、WITHDRAWN 是终态，不能再变。
 */
public enum ApplicationStatus {
    APPLIED,    // 已投递
    VIEWED,     // 企业已查看
    INTERVIEW,  // 面试中
    OFFER,      // 已录用（终态）
    REJECTED,   // 已拒绝（终态）
    WITHDRAWN;  // 学生已撤回（终态，可重新投递）

    private static final java.util.Map<ApplicationStatus, Set<ApplicationStatus>> TRANSITIONS =
            new java.util.EnumMap<>(ApplicationStatus.class);

    static {
        TRANSITIONS.put(APPLIED, EnumSet.of(VIEWED, REJECTED));
        TRANSITIONS.put(VIEWED, EnumSet.of(INTERVIEW, REJECTED));
        TRANSITIONS.put(INTERVIEW, EnumSet.of(OFFER, REJECTED));
        TRANSITIONS.put(OFFER, EnumSet.noneOf(ApplicationStatus.class));
        TRANSITIONS.put(REJECTED, EnumSet.noneOf(ApplicationStatus.class));
        TRANSITIONS.put(WITHDRAWN, EnumSet.noneOf(ApplicationStatus.class));
    }

    /** 企业更新状态时校验：从当前状态能不能变到 target */
    public boolean canTransitionTo(ApplicationStatus target) {
        return TRANSITIONS.getOrDefault(this, Set.of()).contains(target);
    }

    public boolean isTerminal() {
        return TRANSITIONS.getOrDefault(this, Set.of()).isEmpty();
    }
}
