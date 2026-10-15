/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.misc;

import com.furiah.visuals.render.post.PostFrame;
import com.furiah.visuals.render.post.PostProgram;

final class SaturationShader {
    private static final String GRADE = "misc/saturation_grade.fsh";
    private static final String DOWNSCALE = "misc/saturation_downscale.fsh";
    private static PostProgram grade;
    private static PostProgram downscale;
    private static int uGradeSize;
    private static int uGradeValues;
    private static int uGradeDither;
    private static int uDownSize;
    private static int uDownTexel;

    private SaturationShader() {
    }

    private static void link() {
        if (grade == null) {
            grade = PostProgram.linkFile("saturation", GRADE, "uScene");
            uGradeSize = grade.uniform("uSize");
            uGradeValues = grade.uniform("uGrade");
            uGradeDither = grade.uniform("uDither");
            downscale = PostProgram.linkFile("saturation preview", DOWNSCALE, "uScene");
            uDownSize = downscale.uniform("uSize");
            uDownTexel = downscale.uniform("uTexel");
        }
    }

    static void grade(int source, int w, int h, float saturation, float contrast, float vibrance, float amount, boolean dither) {
        SaturationShader.link();
        grade.use();
        PostProgram.set(uGradeSize, w, h);
        PostProgram.set(uGradeValues, saturation, contrast, vibrance, amount);
        PostProgram.set(uGradeDither, dither ? 1.0f : 0.0f);
        PostFrame.bind(0, source);
        PostFrame.quad();
    }

    static void downscale(int source, int srcW, int srcH, int w, int h) {
        SaturationShader.link();
        downscale.use();
        PostProgram.set(uDownSize, w, h);
        PostProgram.set(uDownTexel, 0.25f / (float)w, 0.25f / (float)h);
        PostFrame.bind(0, source);
        PostFrame.quad();
    }
}

