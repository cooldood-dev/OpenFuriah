/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.ContextCapabilities
 *  org.lwjgl.opengl.GL15
 *  org.lwjgl.opengl.GL33
 *  org.lwjgl.opengl.GLContext
 */
package com.furiah.visuals.render;

import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.GLContext;

public final class GpuTimer {
    private static final int SLOTS = 4;
    private final int[] queries = new int[4];
    private final boolean[] pending = new boolean[4];
    private int next;
    private boolean checked;
    private boolean supported;
    private boolean running;
    private float millis;
    private float least;

    public void begin() {
        try {
            if (!this.checked) {
                this.checked = true;
                ContextCapabilities caps = GLContext.getCapabilities();
                this.supported = caps.OpenGL33;
                if (this.supported) {
                    for (int i = 0; i < 4; ++i) {
                        this.queries[i] = GL15.glGenQueries();
                    }
                }
            }
            if (!this.supported || this.running) {
                return;
            }
            this.collect();
            if (this.pending[this.next]) {
                return;
            }
            GL15.glBeginQuery((int)35007, (int)this.queries[this.next]);
            this.running = true;
        }
        catch (LinkageError | RuntimeException e) {
            this.supported = false;
            this.running = false;
        }
    }

    public void end() {
        if (!this.running) {
            return;
        }
        this.running = false;
        try {
            GL15.glEndQuery((int)35007);
            this.pending[this.next] = true;
            this.next = (this.next + 1) % 4;
        }
        catch (LinkageError | RuntimeException e) {
            this.supported = false;
        }
    }

    private void collect() {
        for (int i = 0; i < 4; ++i) {
            if (!this.pending[i] || GL15.glGetQueryObjecti((int)this.queries[i], (int)34919) == 0) continue;
            long nanos = GL33.glGetQueryObjecti64((int)this.queries[i], (int)34918);
            this.pending[i] = false;
            float ms = (float)nanos / 1000000.0f;
            this.millis = this.millis == 0.0f ? ms : this.millis + (ms - this.millis) * 0.1f;
            this.least = this.least == 0.0f ? ms : Math.min(this.least, ms);
        }
    }

    public float millis() {
        return this.millis;
    }

    public float least() {
        return this.least;
    }

    public void reset() {
        this.millis = 0.0f;
        this.least = 0.0f;
    }
}

