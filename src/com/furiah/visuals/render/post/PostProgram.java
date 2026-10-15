/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.render.post;

import com.furiah.visuals.asset.ShaderFiles;
import org.lwjgl.opengl.GL20;

public final class PostProgram {
    private static final String VERTEX = "post/fullscreen.vsh";
    private final String name;
    private final int id;

    private PostProgram(String name, int id) {
        this.name = name;
        this.id = id;
    }

    public static PostProgram linkFile(String name, String fragmentFile, String ... samplers) {
        return PostProgram.link(name, ShaderFiles.require(fragmentFile), samplers);
    }

    public static PostProgram link(String name, String fragment, String ... samplers) {
        int fs;
        int vs = PostProgram.compile(name, 35633, ShaderFiles.require(VERTEX));
        try {
            fs = PostProgram.compile(name, 35632, fragment);
        }
        catch (IllegalStateException e) {
            GL20.glDeleteShader((int)vs);
            throw e;
        }
        int p = GL20.glCreateProgram();
        GL20.glAttachShader((int)p, (int)vs);
        GL20.glAttachShader((int)p, (int)fs);
        GL20.glLinkProgram((int)p);
        GL20.glDeleteShader((int)vs);
        GL20.glDeleteShader((int)fs);
        if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
            String log = GL20.glGetProgramInfoLog((int)p, (int)2048);
            GL20.glDeleteProgram((int)p);
            throw new IllegalStateException("the " + name + " shader did not link: " + log.trim());
        }
        PostProgram program = new PostProgram(name, p);
        GL20.glUseProgram((int)p);
        for (int i = 0; i < samplers.length; ++i) {
            int at = GL20.glGetUniformLocation((int)p, (CharSequence)samplers[i]);
            if (at < 0) continue;
            GL20.glUniform1i((int)at, (int)i);
        }
        return program;
    }

    private static int compile(String name, int type, String source) {
        int s = GL20.glCreateShader((int)type);
        GL20.glShaderSource((int)s, (CharSequence)source);
        GL20.glCompileShader((int)s);
        if (GL20.glGetShaderi((int)s, (int)35713) == 0) {
            String log = GL20.glGetShaderInfoLog((int)s, (int)2048);
            GL20.glDeleteShader((int)s);
            throw new IllegalStateException("the " + name + " shader did not compile: " + log.trim());
        }
        return s;
    }

    public void use() {
        GL20.glUseProgram((int)this.id);
    }

    public int uniform(String uniform) {
        return GL20.glGetUniformLocation((int)this.id, (CharSequence)uniform);
    }

    public static void set(int at, float x) {
        if (at >= 0) {
            GL20.glUniform1f((int)at, (float)x);
        }
    }

    public static void set(int at, float x, float y) {
        if (at >= 0) {
            GL20.glUniform2f((int)at, (float)x, (float)y);
        }
    }

    public static void set(int at, float x, float y, float z) {
        if (at >= 0) {
            GL20.glUniform3f((int)at, (float)x, (float)y, (float)z);
        }
    }

    public static void set(int at, float x, float y, float z, float w) {
        if (at >= 0) {
            GL20.glUniform4f((int)at, (float)x, (float)y, (float)z, (float)w);
        }
    }

    public String name() {
        return this.name;
    }

    public void delete() {
        GL20.glDeleteProgram((int)this.id);
    }

    public static void delete(PostProgram p) {
        if (p != null) {
            p.delete();
        }
    }
}

