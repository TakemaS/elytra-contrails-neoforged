package com.imeetake.compat;

import com.imeetake.rendering.TrailPipelines;
import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.api.v0.IrisProgram;

import static com.imeetake.ElytraTrailsClient.getConfig;

public class IrisCompat {
    static {
        if (!ModStatuses.IRIS_LOADED) {
            throw new RuntimeException("iris isn't loaded.");
        }
    }

    public static void registerPipelines() {
        if (getConfig().alwaysGlowWhenShaderTranslucent) {
            IrisApi.getInstance().assignPipeline(TrailPipelines.PIPELINE_ENTITY_TRANSLUCENT_CULL, IrisProgram.EMISSIVE_ENTITIES);
            IrisApi.getInstance().assignPipeline(TrailPipelines.PIPELINE_ENTITY_TRANSLUCENT_CULL_WIREFRAME, IrisProgram.EMISSIVE_ENTITIES);
        } else {
            IrisApi.getInstance().assignPipeline(TrailPipelines.PIPELINE_ENTITY_TRANSLUCENT_CULL, IrisProgram.ENTITIES_TRANSLUCENT);
            IrisApi.getInstance().assignPipeline(TrailPipelines.PIPELINE_ENTITY_TRANSLUCENT_CULL_WIREFRAME, IrisProgram.ENTITIES_TRANSLUCENT);
        }
        IrisApi.getInstance().assignPipeline(TrailPipelines.PIPELINE_ENTITY_CUTOUT_EMISSIVE_UNLIT, IrisProgram.EMISSIVE_ENTITIES);
        IrisApi.getInstance().assignPipeline(TrailPipelines.PIPELINE_ENTITY_TRANSLUCENT_EMISSIVE_UNLIT, IrisProgram.EMISSIVE_ENTITIES);
        IrisApi.getInstance().assignPipeline(TrailPipelines.PIPELINE_ENTITY_CUTOUT_EMISSIVE_UNLIT_WIREFRAME, IrisProgram.EMISSIVE_ENTITIES);
        IrisApi.getInstance().assignPipeline(TrailPipelines.PIPELINE_ENTITY_TRANSLUCENT_EMISSIVE_UNLIT_WIREFRAME, IrisProgram.EMISSIVE_ENTITIES);
        IrisApi.getInstance().assignPipeline(TrailPipelines.PIPELINE_ENTITY_CUTOUT_LIT, IrisProgram.ENTITIES);
    }

    public static boolean isShadowPassing() {
        return IrisApi.getInstance().isRenderingShadowPass();
    }

    public static boolean isUsingShaders() {
        return IrisApi.getInstance().isShaderPackInUse();
    }

}
