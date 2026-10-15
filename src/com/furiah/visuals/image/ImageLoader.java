/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.furiah.visuals.image;

import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.DataBufferInt;
import java.awt.image.IndexColorModel;
import java.awt.image.Raster;
import java.awt.image.WritableRaster;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ImageLoader {
    public static final long MAX_BYTES = 0x1900000L;
    public static final int HARD_MAX_SIDE = 16384;
    private static final long MAX_DECODE_PIXELS = 0x1000000L;
    public static final String CANT_OPEN = "Can't find or open that file.";
    public static final String PICKER_PATTERN = "*.png;*.jpg;*.jpeg;*.jfif;*.gif;*.bmp;*.webp;*.avif;*.heic";
    private static final Logger LOG = LogManager.getLogger((String)"Furiah's Visuals");
    private static final Set<String> REPORTED = new HashSet<String>();

    private ImageLoader() {
    }

    public static boolean isImageName(String name) {
        String ext = ImageLoader.extension(name);
        if (ext == null) {
            return false;
        }
        if (".tga".equals(ext)) {
            return true;
        }
        for (Format f : Format.values()) {
            if (f == Format.HTML || f == Format.VIDEO || f == Format.TEXT || !f.matches(ext)) continue;
            return true;
        }
        return false;
    }

    static String extension(String name) {
        int dot = name.lastIndexOf(46);
        if (dot <= 0 || dot == name.length() - 1) {
            return null;
        }
        return name.substring(dot).toLowerCase(Locale.ROOT).trim();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Image load(File file, int maxSide, boolean shrink) throws LoadException {
        byte[] bytes = ImageLoader.read(file);
        try {
            Image image = ImageLoader.decode(bytes, file.getName(), maxSide, shrink);
            LOG.debug("Image {}: {} {}x{}, loaded as {}x{}", new Object[]{file.getAbsolutePath(), image.format.shortName, image.fileWidth, image.fileHeight, image.width, image.height});
            return image;
        }
        catch (LoadException e) {
            boolean first;
            String key = file.getAbsolutePath() + "|" + bytes.length + "|" + file.lastModified();
            Set<String> set = REPORTED;
            synchronized (set) {
                first = REPORTED.add(key);
            }
            if (first) {
                LOG.warn("Image {} not loaded: {} ({})", new Object[]{file.getAbsolutePath(), e.getMessage(), ImageLoader.diagnose(bytes), e.getCause()});
            } else {
                LOG.debug("Image {} not loaded again: {}", new Object[]{file.getAbsolutePath(), e.getMessage()});
            }
            throw e;
        }
    }

    public static Image decodeBytes(byte[] bytes, String name, int maxSide, boolean shrink) throws LoadException {
        if ((long)bytes.length > 0x1900000L) {
            throw new LoadException(ImageLoader.tooBig(bytes.length));
        }
        return ImageLoader.decode(bytes, name, maxSide, shrink);
    }

    public static byte[] readBytes(File file) throws LoadException {
        return ImageLoader.read(file);
    }

    public static int[] dimensions(byte[] bytes, String name) throws LoadException {
        int[] nArray;
        Format format = ImageLoader.detect(bytes);
        if (!format.readable) {
            throw new LoadException(ImageLoader.unsupported(format, ImageLoader.extension(name)));
        }
        ImageReader reader = null;
        MemoryCacheImageInputStream in = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes));
        try {
            reader = ImageLoader.readerFor(format);
            reader.setInput(in, true, true);
            int w = reader.getWidth(0);
            int h = reader.getHeight(0);
            if (format == Format.JPEG && ImageLoader.jpegOrientation(bytes) >= 5) {
                int[] nArray2 = new int[]{h, w};
                return nArray2;
            }
            nArray = new int[]{w, h};
        }
        catch (IOException | RuntimeException e) {
            throw new LoadException(ImageLoader.damaged(format, ImageLoader.extension(name)), e);
        }
        finally {
            if (reader != null) {
                reader.dispose();
            }
            try {
                in.close();
            }
            catch (IOException iOException) {}
        }
        return nArray;
    }

    static byte[] read(File file) throws LoadException {
        byte[] bytes;
        String path = file.getAbsolutePath();
        if (!file.isFile()) {
            LOG.warn("Image {} not loaded: it does not exist or is not a file (exists: {}, folder: {})", new Object[]{path, file.exists(), file.isDirectory()});
            throw new LoadException(CANT_OPEN);
        }
        long length = file.length();
        if (length > 0x1900000L) {
            LOG.warn("Image {} not loaded: {} bytes", new Object[]{path, length});
            throw new LoadException(ImageLoader.tooBig(length));
        }
        try {
            bytes = Files.readAllBytes(file.toPath());
        }
        catch (IOException | RuntimeException e) {
            boolean cloud = ImageLoader.isCloudPlaceholder(file);
            LOG.warn("Image {} not loaded: could not read it ({} bytes on disk{})", new Object[]{path, length, cloud ? ", a cloud file that is not on this PC" : "", e});
            throw new LoadException(cloud ? "Can't find or open that file. It's in OneDrive (or another cloud folder) but not on this PC: open it once, or choose \"Always keep on this device\", then try again." : CANT_OPEN, e);
        }
        if ((long)bytes.length > 0x1900000L) {
            throw new LoadException(ImageLoader.tooBig(bytes.length));
        }
        return bytes;
    }

    private static boolean isCloudPlaceholder(File file) {
        try {
            Object attributes = Files.getAttribute(file.toPath(), "dos:attributes", new LinkOption[0]);
            if (attributes instanceof Integer) {
                int a = (Integer)attributes;
                return (a & 0x441000) != 0;
            }
        }
        catch (Exception | LinkageError throwable) {
            // empty catch block
        }
        return false;
    }

    static Image decode(byte[] bytes, String name, int maxSide, boolean shrink) throws LoadException {
        String problem;
        Format format = ImageLoader.detect(bytes);
        String ext = ImageLoader.extension(name);
        if (!format.readable) {
            throw new LoadException(ImageLoader.unsupported(format, ext));
        }
        if (format == Format.JPEG && (problem = ImageLoader.jpegProblem(bytes)) != null) {
            throw new LoadException(problem);
        }
        try {
            return ImageLoader.decodeAs(bytes, format, maxSide, shrink);
        }
        catch (LoadException e) {
            throw e;
        }
        catch (IOException | RuntimeException first) {
            byte[] cleaned;
            Object object = format == Format.PNG ? ImageLoader.stripPng(bytes) : (cleaned = (Object)(format == Format.JPEG ? ImageLoader.stripJpeg(bytes) : null));
            if (cleaned != null) {
                try {
                    Image image = ImageLoader.decodeAs(cleaned, format, maxSide, shrink);
                    LOG.info("Image {}: read without its color profile and optional chunks (the first try said {})", new Object[]{name, first.toString()});
                    return image;
                }
                catch (IOException | RuntimeException second) {
                    first.addSuppressed(second);
                }
            }
            throw new LoadException(ImageLoader.damaged(format, ext), first);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static Image decodeAs(byte[] bytes, Format format, int maxSide, boolean shrink) throws IOException, LoadException {
        ImageReader reader = ImageLoader.readerFor(format);
        MemoryCacheImageInputStream in = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes));
        try {
            int orientation;
            reader.setInput(in, true, true);
            int w = reader.getWidth(0);
            int h = reader.getHeight(0);
            if (w <= 0 || h <= 0) {
                throw new IOException("the header says " + w + "x" + h);
            }
            if (w > 16384 || h > 16384) {
                throw new LoadException(ImageLoader.tooLarge(w, h, 16384));
            }
            if (!(shrink || w <= maxSide && h <= maxSide)) {
                throw new LoadException(ImageLoader.tooLarge(w, h, maxSide));
            }
            int f = 1;
            if (shrink) {
                while (ImageLoader.ceilDiv(w, f) > maxSide || ImageLoader.ceilDiv(h, f) > maxSide || (long)ImageLoader.ceilDiv(w, f) * (long)ImageLoader.ceilDiv(h, f) > 0x1000000L) {
                    ++f;
                }
            }
            ImageReadParam param = reader.getDefaultReadParam();
            if (f > 1) {
                param.setSourceSubsampling(f, f, 0, 0);
            }
            BufferedImage image = reader.read(0, param);
            int[] argb = ImageLoader.toArgb(image, format == Format.PNG ? ImageLoader.pngTransparentKey(bytes) : null);
            int iw = image.getWidth();
            int ih = image.getHeight();
            int fw = w;
            int fh = h;
            if (format == Format.JPEG && (orientation = ImageLoader.jpegOrientation(bytes)) > 1 && orientation <= 8) {
                argb = ImageLoader.orient(argb, iw, ih, orientation);
                if (orientation >= 5) {
                    int t = iw;
                    iw = ih;
                    ih = t;
                    t = fw;
                    fw = fh;
                    fh = t;
                }
            }
            Image image2 = new Image(iw, ih, argb, format, fw, fh);
            return image2;
        }
        finally {
            reader.dispose();
            try {
                in.close();
            }
            catch (IOException iOException) {}
        }
    }

    private static int ceilDiv(int a, int b) {
        return (a + b - 1) / b;
    }

    private static ImageReader readerFor(Format format) throws IOException {
        String name = format == Format.JPEG ? "jpeg" : format.name().toLowerCase(Locale.ROOT);
        Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName(name);
        ImageReader other = null;
        while (readers.hasNext()) {
            ImageReader r = readers.next();
            if (r.getClass().getName().startsWith("com.sun.imageio.")) {
                if (other != null) {
                    other.dispose();
                }
                return r;
            }
            if (other == null) {
                other = r;
                continue;
            }
            r.dispose();
        }
        if (other != null) {
            return other;
        }
        throw new IOException("Java has no " + name + " reader");
    }

    private static int[] toArgb(BufferedImage image, int[] key) {
        int w = image.getWidth();
        int h = image.getHeight();
        int[] out = new int[w * h];
        ColorModel cm = image.getColorModel();
        boolean grey = cm.getColorSpace().getType() == 6 && cm.getNumComponents() <= 2 && !(cm instanceof IndexColorModel);
        WritableRaster raster = image.getRaster();
        if (grey) {
            int bands = raster.getNumBands();
            int greyBits = cm.getComponentSize(0);
            int alphaBits = bands > 1 ? cm.getComponentSize(1) : 8;
            boolean alpha = bands > 1 && cm.hasAlpha();
            int[] sample = new int[bands];
            for (int y = 0; y < h; ++y) {
                for (int x = 0; x < w; ++x) {
                    raster.getPixel(x, y, sample);
                    int g = ImageLoader.to8(sample[0], greyBits);
                    int a = alpha ? ImageLoader.to8(sample[1], alphaBits) : (key != null && key.length == 1 && sample[0] == key[0] ? 0 : 255);
                    out[y * w + x] = a << 24 | g << 16 | g << 8 | g;
                }
            }
            return out;
        }
        image.getRGB(0, 0, w, h, out, 0, w);
        if (key != null && key.length == 3 && !cm.hasAlpha() && raster.getNumBands() >= 3) {
            int[] sample = new int[raster.getNumBands()];
            for (int y = 0; y < h; ++y) {
                for (int x = 0; x < w; ++x) {
                    raster.getPixel(x, y, sample);
                    if (sample[0] != key[0] || sample[1] != key[1] || sample[2] != key[2]) continue;
                    int n = y * w + x;
                    out[n] = out[n] & 0xFFFFFF;
                }
            }
        }
        return out;
    }

    private static int to8(int value, int bits) {
        if (bits == 8) {
            return value & 0xFF;
        }
        int max = (1 << bits) - 1;
        return Math.round((float)value * 255.0f / (float)max);
    }

    static int[] orient(int[] src, int w, int h, int orientation) {
        int nw = orientation >= 5 ? h : w;
        int[] dst = new int[src.length];
        for (int y = 0; y < h; ++y) {
            for (int x = 0; x < w; ++x) {
                switch (orientation) {
                    case 2: {
                        int dx = w - 1 - x;
                        int dy = y;
                        break;
                    }
                    case 3: {
                        int dx = w - 1 - x;
                        int dy = h - 1 - y;
                        break;
                    }
                    case 4: {
                        int dx = x;
                        int dy = h - 1 - y;
                        break;
                    }
                    case 5: {
                        int dx = y;
                        int dy = x;
                        break;
                    }
                    case 6: {
                        int dx = h - 1 - y;
                        int dy = x;
                        break;
                    }
                    case 7: {
                        int dx = h - 1 - y;
                        int dy = w - 1 - x;
                        break;
                    }
                    case 8: {
                        int dx = y;
                        int dy = w - 1 - x;
                        break;
                    }
                    default: {
                        int dx = x;
                        int dy = y;
                    }
                }
                dst[dy * nw + dx] = src[y * w + x];
            }
        }
        return dst;
    }

    public static Format detect(byte[] b) {
        int header;
        int n = b.length;
        if (n == 0) {
            return Format.EMPTY;
        }
        if (ImageLoader.starts(b, 0, 137, 80, 78, 71, 13, 10, 26, 10)) {
            return Format.PNG;
        }
        if (ImageLoader.starts(b, 0, 255, 216, 255)) {
            return Format.JPEG;
        }
        if (ImageLoader.ascii(b, 0, "GIF87a") || ImageLoader.ascii(b, 0, "GIF89a")) {
            return Format.GIF;
        }
        if (ImageLoader.ascii(b, 0, "RIFF") && ImageLoader.ascii(b, 8, "WEBP")) {
            return Format.WEBP;
        }
        if (ImageLoader.ascii(b, 4, "ftyp") && n >= 12) {
            return ImageLoader.isoMedia(b);
        }
        if (ImageLoader.ascii(b, 0, "BM") && n >= 26 && ((header = ImageLoader.le32(b, 14)) == 12 || header == 16 || header == 40 || header == 52 || header == 56 || header == 64 || header == 108 || header == 124)) {
            return Format.BMP;
        }
        if (ImageLoader.starts(b, 0, 73, 73, 42, 0) || ImageLoader.starts(b, 0, 77, 77, 0, 42)) {
            return Format.TIFF;
        }
        if (ImageLoader.ascii(b, 0, "8BPS")) {
            return Format.PSD;
        }
        if ((ImageLoader.starts(b, 0, 0, 0, 1, 0) || ImageLoader.starts(b, 0, 0, 0, 2, 0)) && n >= 6 && (b[4] != 0 || b[5] != 0)) {
            return Format.ICO;
        }
        if (ImageLoader.starts(b, 0, 255, 10) || ImageLoader.starts(b, 0, 0, 0, 0, 12, 74, 88, 76, 32, 13, 10, 135, 10)) {
            return Format.JXL;
        }
        if (ImageLoader.ascii(b, 0, "qoif")) {
            return Format.QOI;
        }
        return ImageLoader.textLike(b);
    }

    private static Format isoMedia(byte[] b) {
        String major = ImageLoader.latin1(b, 8, 4);
        if (major.equals("avif") || major.equals("avis")) {
            return Format.AVIF;
        }
        int box = ImageLoader.be32(b, 0);
        int end = Math.min(b.length, box > 16 && box < 4096 ? box : 64);
        boolean heif = major.startsWith("hei") || major.startsWith("hev") || major.equals("mif1") || major.equals("msf1");
        int p = 16;
        while (p + 4 <= end) {
            String brand = ImageLoader.latin1(b, p, 4);
            if (brand.equals("avif") || brand.equals("avis")) {
                return Format.AVIF;
            }
            if (brand.startsWith("hei") || brand.startsWith("hev") || brand.equals("mif1")) {
                heif = true;
            }
            p += 4;
        }
        return heif ? Format.HEIC : Format.VIDEO;
    }

    private static Format textLike(byte[] b) {
        String text;
        int len;
        int cut;
        int start = ImageLoader.starts(b, 0, 239, 187, 191) ? 3 : 0;
        for (cut = len = Math.min(b.length - start, 1024); cut > 0 && cut > len - 4 && (b[start + cut - 1] & 0xC0) == 128; --cut) {
        }
        if (cut > 0 && (b[start + cut - 1] & 0xC0) == 192) {
            --cut;
        }
        if (start + len < b.length) {
            len = cut;
        }
        try {
            text = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(b, start, len)).toString();
        }
        catch (CharacterCodingException e) {
            return Format.UNKNOWN;
        }
        for (int i = 0; i < text.length(); ++i) {
            char c = text.charAt(i);
            if (c >= ' ' || c == '\t' || c == '\n' || c == '\r' || c == '\f') continue;
            return Format.UNKNOWN;
        }
        String head = text.trim().toLowerCase(Locale.ROOT);
        if (head.startsWith("<!doctype html") || head.startsWith("<html") || head.contains("<html")) {
            return Format.HTML;
        }
        if (head.startsWith("<svg") || head.startsWith("<?xml") && head.contains("<svg")) {
            return Format.SVG;
        }
        return Format.TEXT;
    }

    static String jpegProblem(byte[] b) {
        int p = 2;
        while (p + 4 <= b.length) {
            boolean sof;
            if ((b[p] & 0xFF) != 255) {
                return null;
            }
            int m = b[p + 1] & 0xFF;
            if (m == 255) {
                ++p;
                continue;
            }
            if (m == 1 || m >= 208 && m <= 216) {
                p += 2;
                continue;
            }
            if (m == 217 || m == 218) {
                return null;
            }
            int len = ImageLoader.be16(b, p + 2);
            if (len < 2) {
                return null;
            }
            boolean bl = sof = m >= 192 && m <= 207 && m != 196 && m != 200 && m != 204;
            if (sof && p + 10 <= b.length) {
                int precision = b[p + 4] & 0xFF;
                int components = b[p + 9] & 0xFF;
                if (components == 4) {
                    return "This JPEG uses CMYK colors (made for printing), which the mod can't read. Save it as an RGB JPEG or as PNG and try again.";
                }
                boolean rare = m == 195 || m == 199 || m >= 201 || precision != 8;
                return rare ? "This JPEG uses a rare kind of compression the mod can't read. Save it again as a normal JPEG or as PNG and try again." : null;
            }
            p += 2 + len;
        }
        return null;
    }

    static int jpegOrientation(byte[] b) {
        int p = 2;
        while (p + 4 <= b.length) {
            if ((b[p] & 0xFF) != 255) {
                return 0;
            }
            int m = b[p + 1] & 0xFF;
            if (m == 255) {
                ++p;
                continue;
            }
            if (m == 217 || m == 218) {
                return 0;
            }
            if (m == 1 || m >= 208 && m <= 216) {
                p += 2;
                continue;
            }
            int len = ImageLoader.be16(b, p + 2);
            if (len < 2) {
                return 0;
            }
            if (m == 225 && len >= 16 && ImageLoader.ascii(b, p + 4, "Exif") && b[p + 8] == 0 && b[p + 9] == 0) {
                return ImageLoader.exifOrientation(b, p + 10, Math.min(b.length, p + 2 + len));
            }
            p += 2 + len;
        }
        return 0;
    }

    private static int exifOrientation(byte[] b, int tiff, int end) {
        boolean little;
        if (tiff + 8 > end) {
            return 0;
        }
        boolean bl = little = b[tiff] == 73 && b[tiff + 1] == 73;
        if (!(little || b[tiff] == 77 && b[tiff + 1] == 77)) {
            return 0;
        }
        long ifd = (long)tiff + (little ? (long)ImageLoader.le32(b, tiff + 4) & 0xFFFFFFFFL : (long)ImageLoader.be32(b, tiff + 4) & 0xFFFFFFFFL);
        if (ifd + 2L > (long)end) {
            return 0;
        }
        int count = little ? ImageLoader.le16(b, (int)ifd) : ImageLoader.be16(b, (int)ifd);
        for (int i = 0; i < count; ++i) {
            int tag;
            int e = (int)ifd + 2 + i * 12;
            if (e + 12 > end) {
                return 0;
            }
            int n = tag = little ? ImageLoader.le16(b, e) : ImageLoader.be16(b, e);
            if (tag != 274) continue;
            return little ? ImageLoader.le16(b, e + 8) : ImageLoader.be16(b, e + 8);
        }
        return 0;
    }

    static int[] pngTransparentKey(byte[] b) {
        if (b.length < 33) {
            return null;
        }
        int colorType = b[25] & 0xFF;
        if (colorType != 0 && colorType != 2) {
            return null;
        }
        int p = 8;
        while (p + 12 <= b.length) {
            int len = ImageLoader.be32(b, p);
            if (len < 0 || (long)p + 12L + (long)len > (long)b.length) {
                return null;
            }
            if (ImageLoader.ascii(b, p + 4, "IDAT") || ImageLoader.ascii(b, p + 4, "IEND")) {
                return null;
            }
            if (ImageLoader.ascii(b, p + 4, "tRNS")) {
                if (colorType == 0 && len >= 2) {
                    return new int[]{ImageLoader.be16(b, p + 8)};
                }
                if (colorType == 2 && len >= 6) {
                    return new int[]{ImageLoader.be16(b, p + 8), ImageLoader.be16(b, p + 10), ImageLoader.be16(b, p + 12)};
                }
                return null;
            }
            p += 12 + len;
        }
        return null;
    }

    static byte[] stripPng(byte[] b) {
        int len;
        ByteArrayOutputStream out = new ByteArrayOutputStream(b.length);
        out.write(b, 0, 8);
        int p = 8;
        boolean ended = false;
        boolean data = false;
        while (p + 12 <= b.length && (len = ImageLoader.be32(b, p)) >= 0 && (long)p + 12L + (long)len <= (long)b.length) {
            String type = ImageLoader.latin1(b, p + 4, 4);
            if (type.equals("IHDR") || type.equals("PLTE") || type.equals("tRNS") || type.equals("IDAT") || type.equals("IEND")) {
                out.write(b, p, 12 + len);
                data |= type.equals("IDAT");
            }
            p += 12 + len;
            if (!type.equals("IEND")) continue;
            ended = true;
            break;
        }
        if (!data) {
            return null;
        }
        if (!ended) {
            out.write(new byte[]{0, 0, 0, 0, 73, 69, 78, 68, -82, 66, 96, -126}, 0, 12);
        }
        return out.toByteArray();
    }

    static byte[] stripJpeg(byte[] b) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(b.length);
        out.write(b, 0, 2);
        int p = 2;
        while (p + 4 <= b.length) {
            boolean optional;
            if ((b[p] & 0xFF) != 255) {
                return null;
            }
            int m = b[p + 1] & 0xFF;
            if (m == 218) {
                out.write(b, p, b.length - p);
                return out.toByteArray();
            }
            if (m == 255) {
                ++p;
                continue;
            }
            if (m == 1 || m >= 208 && m <= 215) {
                out.write(b, p, 2);
                p += 2;
                continue;
            }
            int len = ImageLoader.be16(b, p + 2);
            if (len < 2 || p + 2 + len > b.length) {
                return null;
            }
            boolean bl = optional = m >= 225 && m <= 239 && m != 238;
            if (!optional) {
                out.write(b, p, 2 + len);
            }
            p += 2 + len;
        }
        return null;
    }

    static String unsupported(Format f, String ext) {
        String named = ext == null ? " with no extension" : (f.matches(ext) ? "" : " with a " + ext + " name");
        switch (f) {
            case EMPTY: {
                return "This file is empty (0 bytes). Save the image again and try again.";
            }
            case HTML: {
                return "This file is a web page" + named + ", not an image. Open the image by itself in your browser, save it, and try again.";
            }
            case TEXT: {
                return "This file is text" + named + ", not an image.";
            }
            case VIDEO: {
                return "This file is a video" + named + ", not an image.";
            }
            case SVG: {
                return "This file is an SVG drawing" + named + ". Export it as PNG and try again.";
            }
            case UNKNOWN: {
                if (".tga".equals(ext)) {
                    return "TGA images can't be used. Save it as PNG and try again.";
                }
                return ext == null ? "This file isn't a PNG, JPG, GIF or BMP image (or it's damaged)." : "This file has a " + ext + " name, but it isn't a PNG, JPG, GIF or BMP image (or it's damaged).";
            }
        }
        return named.isEmpty() ? f.shortName + " images can't be used. Save it as PNG and try again." : "This file is " + f.description + named + ". Save it as PNG and try again.";
    }

    private static String damaged(Format f, String ext) {
        String named = ext != null && !f.matches(ext) ? " (named " + ext + ")" : "";
        return "This " + f.shortName + " image" + named + " is damaged or incomplete, so it can't be read. Open it in an image editor, save it again and try again.";
    }

    private static String tooBig(long bytes) {
        return String.format(Locale.ROOT, "This file is %.1f MB; images can be up to 25 MB. Save a smaller version and try again.", (double)bytes / 1048576.0);
    }

    private static String tooLarge(int w, int h, int max) {
        return "This image is " + w + "\u00d7" + h + " pixels; the most is " + max + " on each side. Scale it down and try again.";
    }

    static String diagnose(byte[] b) {
        StringBuilder sb = new StringBuilder();
        sb.append(b.length).append(" bytes, starts");
        for (int i = 0; i < Math.min(16, b.length); ++i) {
            sb.append(' ').append(String.format(Locale.ROOT, "%02X", b[i] & 0xFF));
        }
        return sb.toString();
    }

    private static boolean starts(byte[] b, int at, int ... values) {
        if (at + values.length > b.length) {
            return false;
        }
        for (int i = 0; i < values.length; ++i) {
            if ((b[at + i] & 0xFF) == (values[i] & 0xFF)) continue;
            return false;
        }
        return true;
    }

    private static boolean ascii(byte[] b, int at, String s) {
        if (at < 0 || at + s.length() > b.length) {
            return false;
        }
        for (int i = 0; i < s.length(); ++i) {
            if ((b[at + i] & 0xFF) == s.charAt(i)) continue;
            return false;
        }
        return true;
    }

    private static String latin1(byte[] b, int at, int n) {
        if (at + n > b.length) {
            return "";
        }
        return new String(b, at, n, StandardCharsets.ISO_8859_1);
    }

    private static int be16(byte[] b, int at) {
        return (b[at] & 0xFF) << 8 | b[at + 1] & 0xFF;
    }

    private static int le16(byte[] b, int at) {
        return (b[at + 1] & 0xFF) << 8 | b[at] & 0xFF;
    }

    private static int be32(byte[] b, int at) {
        return (b[at] & 0xFF) << 24 | (b[at + 1] & 0xFF) << 16 | (b[at + 2] & 0xFF) << 8 | b[at + 3] & 0xFF;
    }

    private static int le32(byte[] b, int at) {
        return (b[at + 3] & 0xFF) << 24 | (b[at + 2] & 0xFF) << 16 | (b[at + 1] & 0xFF) << 8 | b[at] & 0xFF;
    }

    public static final class LoadException
    extends Exception {
        public LoadException(String message) {
            super(message);
        }

        public LoadException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public static final class Image {
        public final int width;
        public final int height;
        public final int[] argb;
        public final Format format;
        public final int fileWidth;
        public final int fileHeight;

        Image(int width, int height, int[] argb, Format format, int fileWidth, int fileHeight) {
            this.width = width;
            this.height = height;
            this.argb = argb;
            this.format = format;
            this.fileWidth = fileWidth;
            this.fileHeight = fileHeight;
        }

        public BufferedImage toBufferedImage() {
            DataBufferInt buffer = new DataBufferInt(this.argb, this.argb.length);
            WritableRaster raster = Raster.createPackedRaster(buffer, this.width, this.height, this.width, new int[]{0xFF0000, 65280, 255, -16777216}, null);
            return new BufferedImage(ColorModel.getRGBdefault(), raster, false, null);
        }
    }

    public static enum Format {
        PNG("a PNG image", "PNG", true, ".png", ".apng"),
        JPEG("a JPEG image", "JPEG", true, ".jpg", ".jpeg", ".jpe", ".jfif", ".jif", ".pjpeg", ".pjp"),
        GIF("a GIF image", "GIF", true, ".gif"),
        BMP("a BMP image", "BMP", true, ".bmp", ".dib"),
        WEBP("a WebP image", "WebP", false, ".webp"),
        AVIF("an AVIF image", "AVIF", false, ".avif"),
        HEIC("a HEIC image", "HEIC", false, ".heic", ".heif", ".hif"),
        JXL("a JPEG XL image", "JPEG XL", false, ".jxl"),
        TIFF("a TIFF image", "TIFF", false, ".tif", ".tiff"),
        PSD("a Photoshop file", "Photoshop", false, ".psd"),
        ICO("an icon file (ICO)", "ICO", false, ".ico", ".cur"),
        QOI("a QOI image", "QOI", false, ".qoi"),
        SVG("an SVG drawing", "SVG", false, ".svg"),
        HTML("a web page", "HTML", false, ".html", ".htm"),
        VIDEO("a video", "video", false, ".mp4", ".mov", ".m4v", ".3gp"),
        TEXT("a text file", "text", false, ".txt"),
        EMPTY("an empty file", "empty", false, new String[0]),
        UNKNOWN("not an image", "unknown", false, new String[0]);

        public final String description;
        public final String shortName;
        public final boolean readable;
        private final String[] extensions;

        private Format(String description, String shortName, boolean readable, String ... extensions) {
            this.description = description;
            this.shortName = shortName;
            this.readable = readable;
            this.extensions = extensions;
        }

        public boolean matches(String ext) {
            for (String e : this.extensions) {
                if (!e.equals(ext)) continue;
                return true;
            }
            return false;
        }

        public String extension() {
            return this.extensions.length > 0 ? this.extensions[0] : "";
        }
    }
}

