package edu.nuc.powerimsback.util;

import cn.dev33.satoken.stp.StpUtil;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Long getLoginUserIdOrNull() {
        try {
            Object loginId = StpUtil.getLoginIdDefaultNull();
            return loginId == null ? null : Long.parseLong(String.valueOf(loginId));
        } catch (Exception exception) {
            return null;
        }
    }

    public static Long getLoginUserId() {
        return Long.parseLong(StpUtil.getLoginIdAsString());
    }
}
