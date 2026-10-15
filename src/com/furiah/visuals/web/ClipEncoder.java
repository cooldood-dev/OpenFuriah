/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.web;

import com.furiah.visuals.web.ClipCapture;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public final class ClipEncoder {
    public static final long MAX_BYTES = 1500000L;
    private static final int[] WEBM_CRF = new int[]{32, 36, 40, 45};
    private static final int[] MP4_CRF = new int[]{23, 26, 29, 33};
    private final String ffmpeg;
    private final ThreadPoolExecutor pool;
    private volatile int threads;

    public ClipEncoder(String ffmpeg, int parallel, int threads) {
        this.ffmpeg = ffmpeg;
        this.threads = threads;
        this.pool = new ThreadPoolExecutor(parallel, parallel, 30L, TimeUnit.SECONDS, new LinkedBlockingQueue<Runnable>(), new ThreadFactory(){
            private int n;

            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "Furiah clip encoder " + ++this.n);
                t.setDaemon(true);
                return t;
            }
        });
    }

    public void widen(int parallel, int threadsEach) {
        this.threads = threadsEach;
        if (parallel > this.pool.getMaximumPoolSize()) {
            this.pool.setMaximumPoolSize(parallel);
            this.pool.setCorePoolSize(parallel);
        } else {
            this.pool.setCorePoolSize(parallel);
            this.pool.setMaximumPoolSize(parallel);
        }
    }

    public Future<Result> submit(final Job job) {
        return this.pool.submit(new Callable<Result>(){

            @Override
            public Result call() {
                return ClipEncoder.this.make(job);
            }
        });
    }

    public void shutdown() {
        this.pool.shutdownNow();
    }

    private Result make(Job job) {
        Result r = new Result(job);
        try {
            job.capture.waitDone();
        }
        catch (IOException e) {
            r.problems.add("recording: " + e.getMessage());
            return r;
        }
        job.dir.mkdirs();
        File webm = new File(job.dir, job.style + ".webm");
        File mp4 = new File(job.dir, job.style + ".mp4");
        File jpg = new File(job.dir, job.style + ".jpg");
        try {
            int wi = 0;
            int mi = 0;
            this.run(job, this.both(job, WEBM_CRF[wi], MP4_CRF[mi], webm, mp4));
            while (webm.length() > 1500000L && wi + 1 < WEBM_CRF.length) {
                this.run(job, this.one(job, true, WEBM_CRF[++wi], webm));
            }
            while (mp4.length() > 1500000L && mi + 1 < MP4_CRF.length) {
                this.run(job, this.one(job, false, MP4_CRF[++mi], mp4));
            }
            r.webmCrf = WEBM_CRF[wi];
            r.mp4Crf = MP4_CRF[mi];
            this.run(job, this.poster(job, mp4, jpg));
            r.webm = webm.length();
            r.mp4 = mp4.length();
            r.jpg = jpg.length();
            if (r.webm > 1500000L || r.mp4 > 1500000L) {
                r.problems.add(String.format(Locale.ROOT, "over %.1f MB even at the lowest quality", 1.5));
            }
            boolean bl = r.ok = r.webm > 0L && r.mp4 > 0L && r.jpg > 0L;
            if (!r.ok) {
                r.problems.add("a file came out empty");
            }
        }
        catch (IOException e) {
            r.problems.add(e.getMessage());
        }
        if (r.ok) {
            job.raw.delete();
        }
        return r;
    }

    private static String loopFilter(Job job, String out) {
        String d = ClipEncoder.num(job.fade);
        String l = ClipEncoder.num(job.loop);
        String at = ClipEncoder.num(job.loop - job.fade);
        return "[0:v]split=2[a][b];[a]trim=start=" + d + ":duration=" + l + ",setpts=PTS-STARTPTS[body];[b]trim=start=0:duration=" + d + ",setpts=PTS-STARTPTS[head];[body][head]xfade=transition=fade:duration=" + d + ":offset=" + at + ",format=yuv420p" + out;
    }

    private List<String> both(Job job, int webmCrf, int mp4Crf, File webm, File mp4) {
        List<String> c = this.start(job.raw);
        ClipEncoder.add(c, "-filter_complex", ClipEncoder.loopFilter(job, ",split=2[w][m]"));
        ClipEncoder.add(c, "-map", "[w]");
        this.webm(c, webmCrf, webm);
        ClipEncoder.add(c, "-map", "[m]");
        this.mp4(c, mp4Crf, mp4);
        return c;
    }

    private List<String> one(Job job, boolean isWebm, int crf, File out) {
        List<String> c = this.start(job.raw);
        ClipEncoder.add(c, "-filter_complex", ClipEncoder.loopFilter(job, "[v]"), "-map", "[v]");
        if (isWebm) {
            this.webm(c, crf, out);
        } else {
            this.mp4(c, crf, out);
        }
        return c;
    }

    private List<String> poster(Job job, File mp4, File jpg) {
        ArrayList<String> c = new ArrayList<String>();
        ClipEncoder.add(c, this.ffmpeg, "-hide_banner", "-loglevel", "error", "-y", "-ss", ClipEncoder.num(Math.max(0.0, Math.min(job.poster, job.loop - 0.1))), "-i", mp4.getAbsolutePath(), "-frames:v", "1", "-q:v", "3", "-update", "1", jpg.getAbsolutePath());
        return c;
    }

    private List<String> start(File raw) {
        ArrayList<String> c = new ArrayList<String>();
        ClipEncoder.add(c, this.ffmpeg, "-hide_banner", "-loglevel", "error", "-y", "-i", raw.getAbsolutePath());
        return c;
    }

    private void webm(List<String> c, int crf, File out) {
        ClipEncoder.add(c, "-an", "-c:v", "libvpx-vp9", "-b:v", "0", "-crf", String.valueOf(crf), "-deadline", "good", "-cpu-used", "2", "-row-mt", "1", "-threads", String.valueOf(this.threads), "-g", "600", "-pix_fmt", "yuv420p", out.getAbsolutePath());
    }

    private void mp4(List<String> c, int crf, File out) {
        ClipEncoder.add(c, "-an", "-c:v", "libx264", "-preset", "slow", "-crf", String.valueOf(crf), "-profile:v", "high", "-pix_fmt", "yuv420p", "-movflags", "+faststart", "-threads", String.valueOf(this.threads), "-g", "600", out.getAbsolutePath());
    }

    private void run(Job job, List<String> cmd) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        pb.redirectOutput(ProcessBuilder.Redirect.appendTo(job.log));
        Process p = pb.start();
        try {
            if (!p.waitFor(10L, TimeUnit.MINUTES)) {
                p.destroy();
                throw new IOException("ffmpeg took over 10 minutes");
            }
        }
        catch (InterruptedException e) {
            p.destroy();
            Thread.currentThread().interrupt();
            throw new IOException("interrupted", e);
        }
        if (p.exitValue() != 0) {
            throw new IOException("ffmpeg ended with " + p.exitValue() + " (see " + job.log.getName() + ")");
        }
    }

    private static String num(double v) {
        return String.format(Locale.ROOT, "%.3f", v);
    }

    private static void add(List<String> c, String ... args) {
        Collections.addAll(c, args);
    }

    public static final class Result {
        public final Job job;
        public boolean ok;
        public long webm;
        public long mp4;
        public long jpg;
        public int webmCrf;
        public int mp4Crf;
        public final List<String> problems = new ArrayList<String>();

        Result(Job job) {
            this.job = job;
        }

        public String summary() {
            return this.ok ? String.format(Locale.ROOT, "webm %.2f MB (crf %d), mp4 %.2f MB (crf %d), jpg %d KB", (double)this.webm / 1000000.0, this.webmCrf, (double)this.mp4 / 1000000.0, this.mp4Crf, this.jpg / 1000L) : "failed: " + this.problems;
        }
    }

    public static final class Job {
        public final String section;
        public final String style;
        final ClipCapture capture;
        final File raw;
        final File log;
        final File dir;
        final double loop;
        final double fade;
        final double poster;

        public Job(String section, String style, ClipCapture capture, File raw, File log, File dir, double loop, double fade, double poster) {
            this.section = section;
            this.style = style;
            this.capture = capture;
            this.raw = raw;
            this.log = log;
            this.dir = dir;
            this.loop = loop;
            this.fade = fade;
            this.poster = poster;
        }

        public String name() {
            return this.section + "/" + this.style;
        }
    }
}

