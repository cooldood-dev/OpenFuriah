/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark.data;

import com.sun.management.OperatingSystemMXBean;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.nio.charset.Charset;
import java.util.Locale;

public final class SystemStats {
    private static final boolean WINDOWS = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    private static final String COUNTER = "\\GPU Engine(*engtype_3D)\\Utilization Percentage";
    private volatile float cpuSystem = -1.0f;
    private volatile float cpuProcess = -1.0f;
    private volatile float gpu = -1.0f;
    private volatile String gpuNote = "Measuring\u2026";
    private volatile String cpuNote = "Measuring\u2026";
    private volatile boolean cpuWanted;
    private volatile boolean gpuWanted;
    private volatile long wantedUntil;
    private Thread cpuThread;
    private Thread gpuThread;
    private volatile Process process;
    private boolean typeperfFailed;

    public float cpuSystem() {
        return this.cpuSystem;
    }

    public float cpuProcess() {
        return this.cpuProcess;
    }

    public String cpuNote() {
        return this.cpuNote;
    }

    public float gpu() {
        return this.gpu;
    }

    public String gpuNote() {
        return this.gpuNote;
    }

    public synchronized void want(boolean cpu, boolean gpuToo) {
        long now = System.currentTimeMillis();
        if (cpu || gpuToo) {
            this.wantedUntil = now + 2000L;
        }
        this.cpuWanted = cpu;
        this.gpuWanted = gpuToo;
        if (cpu && (this.cpuThread == null || !this.cpuThread.isAlive())) {
            this.cpuThread = SystemStats.daemon(new Runnable(){

                @Override
                public void run() {
                    SystemStats.this.cpuLoop();
                }
            }, "Furiah's Visuals CPU");
        }
        if (gpuToo && (this.gpuThread == null || !this.gpuThread.isAlive())) {
            this.gpuThread = SystemStats.daemon(new Runnable(){

                @Override
                public void run() {
                    SystemStats.this.gpuLoop();
                }
            }, "Furiah's Visuals GPU");
        }
    }

    public synchronized void stop() {
        this.cpuWanted = false;
        this.gpuWanted = false;
        this.wantedUntil = 0L;
        Process p = this.process;
        if (p != null) {
            p.destroy();
        }
        if (this.gpuThread != null) {
            this.gpuThread.interrupt();
        }
        if (this.cpuThread != null) {
            this.cpuThread.interrupt();
        }
    }

    private boolean stillWanted(boolean gpuSide) {
        return (gpuSide ? this.gpuWanted : this.cpuWanted) && System.currentTimeMillis() < this.wantedUntil;
    }

    private static Thread daemon(Runnable r, String name) {
        Thread t = new Thread(r, name);
        t.setDaemon(true);
        t.setPriority(1);
        t.start();
        return t;
    }

    private void cpuLoop() {
        OperatingSystemMXBean os;
        try {
            os = (OperatingSystemMXBean)ManagementFactory.getOperatingSystemMXBean();
        }
        catch (Throwable t) {
            this.cpuNote = "CPU load is not available on this Java";
            return;
        }
        this.cpuNote = "Whole system, or Minecraft only (see its options)";
        while (this.stillWanted(false)) {
            try {
                double sys = os.getSystemCpuLoad();
                double proc = os.getProcessCpuLoad();
                this.cpuSystem = sys < 0.0 ? -1.0f : (float)(sys * 100.0);
                this.cpuProcess = proc < 0.0 ? -1.0f : (float)(proc * 100.0);
                Thread.sleep(1000L);
            }
            catch (InterruptedException e) {
                return;
            }
            catch (Throwable t) {
                this.cpuNote = "CPU load is not available on this Java";
                this.cpuProcess = -1.0f;
                this.cpuSystem = -1.0f;
                return;
            }
        }
    }

    private void gpuLoop() {
        while (this.stillWanted(true)) {
            try {
                if (WINDOWS && !this.typeperfFailed) {
                    if (this.typeperfRound()) continue;
                    this.typeperfFailed = true;
                    continue;
                }
                String smi = SystemStats.nvidiaSmi();
                if (smi != null) {
                    this.nvidiaRound(smi);
                    Thread.sleep(1500L);
                    continue;
                }
                this.gpu = -1.0f;
                this.gpuNote = WINDOWS ? "No GPU counters here (Windows 10 or newer with a current graphics driver needed)" : "GPU usage cannot be read on this system";
                Thread.sleep(5000L);
            }
            catch (InterruptedException e) {
                return;
            }
            catch (Throwable t) {
                this.gpu = -1.0f;
                this.gpuNote = "GPU usage could not be read";
                try {
                    Thread.sleep(5000L);
                }
                catch (InterruptedException e) {
                    return;
                }
            }
        }
        this.gpu = -1.0f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean typeperfRound() throws Exception {
        Process p;
        ProcessBuilder pb = new ProcessBuilder("typeperf", COUNTER, "-si", "1", "-sc", "60");
        pb.redirectErrorStream(true);
        this.process = p = pb.start();
        int samples = 0;
        boolean header = false;
        try {
            String line;
            BufferedReader in = new BufferedReader(new InputStreamReader(p.getInputStream(), Charset.defaultCharset()));
            while ((line = in.readLine()) != null) {
                if (!this.stillWanted(true)) {
                    break;
                }
                String l = line.trim();
                if (l.isEmpty()) continue;
                if (!l.startsWith("\"")) {
                    if (header || samples != 0 || !l.toLowerCase(Locale.ROOT).contains("error") && !l.contains("0x")) continue;
                    boolean bl = false;
                    return bl;
                }
                if (!header) {
                    header = true;
                    continue;
                }
                float sum = 0.0f;
                String[] cells = l.split("\",\"");
                for (int i = 1; i < cells.length; ++i) {
                    String v = cells[i].replace("\"", "").replace(',', '.').trim();
                    if (v.isEmpty()) continue;
                    try {
                        sum += Float.parseFloat(v);
                        continue;
                    }
                    catch (NumberFormatException numberFormatException) {
                        // empty catch block
                    }
                }
                this.gpu = Math.max(0.0f, Math.min(100.0f, sum));
                this.gpuNote = "3D engines of every GPU, like Task Manager (Windows performance counters)";
                ++samples;
            }
        }
        finally {
            p.destroy();
            this.process = null;
        }
        return samples > 0 || header;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void nvidiaRound(String smi) throws Exception {
        Process p;
        ProcessBuilder pb = new ProcessBuilder(smi, "--query-gpu=utilization.gpu", "--format=csv,noheader,nounits");
        pb.redirectErrorStream(true);
        this.process = p = pb.start();
        try {
            String line;
            BufferedReader in = new BufferedReader(new InputStreamReader(p.getInputStream(), Charset.defaultCharset()));
            float max = -1.0f;
            while ((line = in.readLine()) != null) {
                try {
                    max = Math.max(max, Float.parseFloat(line.trim()));
                }
                catch (NumberFormatException numberFormatException) {}
            }
            if (max >= 0.0f) {
                this.gpu = Math.min(100.0f, max);
                this.gpuNote = "NVIDIA GPU (nvidia-smi)";
            }
        }
        finally {
            p.destroy();
            this.process = null;
        }
    }

    private static String nvidiaSmi() {
        String[] candidates;
        String[] stringArray;
        if (WINDOWS) {
            String[] stringArray2 = new String[2];
            stringArray2[0] = System.getenv("SystemRoot") + "\\System32\\nvidia-smi.exe";
            stringArray = stringArray2;
            stringArray2[1] = "C:\\Program Files\\NVIDIA Corporation\\NVSMI\\nvidia-smi.exe";
        } else {
            String[] stringArray3 = new String[2];
            stringArray3[0] = "/usr/bin/nvidia-smi";
            stringArray = stringArray3;
            stringArray3[1] = "/usr/local/bin/nvidia-smi";
        }
        for (String c : candidates = stringArray) {
            if (c == null || !new File(c).isFile()) continue;
            return c;
        }
        return null;
    }
}

