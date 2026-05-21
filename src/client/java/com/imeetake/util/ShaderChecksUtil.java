package com.imeetake.util;

import com.imeetake.compat.ModStatuses;
import com.imeetake.compat.IrisCompat;

public final class ShaderChecksUtil {
    private ShaderChecksUtil() {
    }

    public static boolean isShadowPass() {
        if (!ModStatuses.IRIS_LOADED) return false;
        return IrisCompat.isShadowPassing();
    }

    @SuppressWarnings("unused")
    public static boolean isUsingShaders() {
        if (!ModStatuses.IRIS_LOADED) return false;
        return IrisCompat.isUsingShaders();
    }
}
