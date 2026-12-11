package com.shoesstore.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * Nạp và thu nhỏ ảnh sản phẩm (có bộ nhớ đệm). Nếu không tìm thấy file ảnh sẽ trả về ảnh thay thế.
 */
public final class ImageLoader {

  /** Thư mục lưu ảnh do người dùng tải lên (tương đối với thư mục chạy ứng dụng). */
  public static final String UPLOAD_DIR = "data/images/products";

  private static final Map<String, ImageIcon> CACHE = new ConcurrentHashMap<>();

  private ImageLoader() {
  }

  /** Tìm file ảnh từ đường dẫn lưu trong CSDL (tuyệt đối hoặc tương đối). */
  public static File resolve(String path) {
    if (path == null || path.isBlank()) {
      return null;
    }
    String p = path.trim().replace("\\\\", "\\");
    File f = new File(p);
    if (f.isFile()) {
      return f;
    }
    // đường dẫn tương đối kiểu "./src/main/java/config/image/..." khi chạy từ thư mục khác
    String rel = p.startsWith("./") ? p.substring(2) : p;
    File inUserDir = new File(System.getProperty("user.dir"), rel);
    return inUserDir.isFile() ? inUserDir : null;
  }

  public static ImageIcon load(String path, int width, int height) {
    String key = path + "@" + width + "x" + height;
    return CACHE.computeIfAbsent(key, k -> {
      try {
        BufferedImage img = null;
        File f = resolve(path);
        if (f != null) {
          img = ImageIO.read(f);
        } else {
          java.net.URL res = classpathResource(path);
          if (res != null) {
            img = ImageIO.read(res);
          }
        }
        if (img != null) {
          return new ImageIcon(fit(img, width, height));
        }
      } catch (IOException ignored) {
        // dùng ảnh thay thế
      }
      return new ImageIcon(placeholder(width, height));
    });
  }

  /**
   * Ảnh đóng gói sẵn trong chương trình, ví dụ "resources/products/nike-air-force-1.jpg"
   * hoặc "./src/main/java/resources/products/...". Dùng được cả khi chạy từ file jar.
   */
  private static java.net.URL classpathResource(String path) {
    if (path == null || path.isBlank()) {
      return null;
    }
    String p = path.trim().replace('\\', '/');
    if (p.startsWith("./")) {
      p = p.substring(2);
    }
    int idx = p.indexOf("src/main/java/");
    if (idx >= 0) {
      p = p.substring(idx + "src/main/java/".length());
    }
    return ImageLoader.class.getResource(p.startsWith("/") ? p : "/" + p);
  }

  public static void evict(String path) {
    CACHE.keySet().removeIf(k -> k.startsWith(path + "@"));
  }

  /** Thu nhỏ ảnh giữ nguyên tỉ lệ, căn giữa trên nền trắng. */
  private static Image fit(BufferedImage src, int w, int h) {
    double scale = Math.min((double) w / src.getWidth(), (double) h / src.getHeight());
    int nw = Math.max(1, (int) Math.round(src.getWidth() * scale));
    int nh = Math.max(1, (int) Math.round(src.getHeight() * scale));
    BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = out.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.drawImage(src, (w - nw) / 2, (h - nh) / 2, nw, nh, null);
    g.dispose();
    return out;
  }

  /** Ảnh thay thế: hình chiếc giày đơn giản. */
  public static Image placeholder(int w, int h) {
    BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = out.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setPaint(new GradientPaint(0, 0, new Color(241, 245, 249), 0, h, new Color(226, 232, 240)));
    g.fillRect(0, 0, w, h);
    // thân giày
    int sw = (int) (w * 0.62);
    int sh = (int) (h * 0.26);
    int x = (w - sw) / 2;
    int y = (int) (h * 0.40);
    g.setColor(new Color(148, 163, 184));
    g.fillRoundRect(x, y, (int) (sw * 0.55), sh, sh / 2, sh / 2);
    g.fillRoundRect(x, y + sh / 3, sw, (int) (sh * 0.67), sh / 2, sh / 2);
    g.setColor(new Color(100, 116, 139));
    g.fillRoundRect(x - 2, y + sh - sh / 6, sw + 4, sh / 4, sh / 4, sh / 4);
    if (w >= 100) {
      g.setColor(new Color(100, 116, 139));
      g.setFont(new Font(UI.FONT_FAMILY, Font.PLAIN, Math.max(10, w / 14)));
      String s = "Chưa có ảnh";
      int tw = g.getFontMetrics().stringWidth(s);
      g.drawString(s, (w - tw) / 2, (int) (h * 0.85));
    }
    g.dispose();
    return out;
  }

  /**
   * Sao chép ảnh người dùng chọn vào thư mục dữ liệu của ứng dụng để không phụ thuộc vào file gốc.
   *
   * @return đường dẫn tương đối để lưu vào CSDL
   */
  public static String importImage(File source) throws IOException {
    String name = source.getName();
    String ext = name.contains(".") ? name.substring(name.lastIndexOf('.')).toLowerCase() : ".png";
    Path dir = Paths.get(UPLOAD_DIR);
    Files.createDirectories(dir);
    Path target = dir.resolve(UUID.randomUUID().toString().substring(0, 8) + ext);
    Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
    return "./" + UPLOAD_DIR + "/" + target.getFileName();
  }
}
