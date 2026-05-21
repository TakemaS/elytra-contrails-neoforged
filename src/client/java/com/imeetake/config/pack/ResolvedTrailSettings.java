package com.imeetake.config.pack;

import com.imeetake.network.ClientPlayerConfigStore;

import static com.imeetake.config.pack.TrailPackConfigManager.resolveTrailFromPlayerConfig;

public record ResolvedTrailSettings(
        boolean enableTrail,
        boolean enableRandomWidth,
        boolean speedDependentTrail,
        double maxWidth,
        double trailLifetime,
        double trailMinSpeed,
        double startRampDistance,
        double endRampDistance,
        double randomWidthVariation,
        int color,
        String prideTrail,
        boolean fadeStart,
        double fadeStartDistance,
        boolean lifeTimeFade,
        boolean glowingTrails,
        boolean translucentTrails,
        boolean wireframeTrails,
        boolean alwaysShowTrailDuringTwirl,
        boolean increaseWidthOverTime,
        double startingWidthMultiplier,
        double endingWidthMultiplier,
        double distanceTillTrailStart,
        boolean endDistanceFade,
        double endDistanceFadeAmount,
        boolean speedBasedAlpha,
        double minAlphaSpeed,
        double maxAlphaSpeed,
        boolean speedBasedWidth,
        double minWidthSpeed,
        double maxWidthSpeed,
        double distanceTillTrailEnd
) {
    public static ResolvedTrailSettings defaults(boolean isLeftWing) {
        return resolveTrailFromPlayerConfig(ClientPlayerConfigStore.getLocalPlayerConfig(), isLeftWing);
    }
}

