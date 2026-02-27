package cn.wisteria.common.util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Base64;
import java.util.Random;

/**
 * 图形验证码工具类
 */
public class CaptchaGeneratorUtils {

    // 验证码字符集（排除容易混淆的字符如 0, O, 1, I, l 等）
    private static final String CHAR_SET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnopqrstuvwxyz";
    private static final int WIDTH = 120;    // 图片宽度
    private static final int HEIGHT = 40;    // 图片高度
    private static final int CODE_LENGTH = 4; // 验证码长度
    private static final int LINE_COUNT = 10; // 干扰线数量
    private static final int DOT_COUNT = 100; // 干扰点数量

    /**
     * 生成验证码图片和对应的代码
     *
     * @return 包含图片Base64字符串和验证码的数组 [imageBase64, code]
     */
    public static String[] generateCaptcha() {
        // 1. 创建内存图像
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();

        try {
            // 2. 设置背景色（浅色）
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, WIDTH, HEIGHT);

            // 3. 设置字体
            Font font = new Font("Arial", Font.BOLD + Font.ITALIC, 30);
            g2d.setFont(font);

            // 4. 生成随机验证码
            StringBuilder codeBuilder = new StringBuilder();
            for (int i = 0; i < CODE_LENGTH; i++) {
                Random random = new Random(System.nanoTime());
                // 随机获取字符
                String charStr = String.valueOf(CHAR_SET.charAt(random.nextInt(CHAR_SET.length())));
                codeBuilder.append(charStr);

                // 设置随机颜色（深色）
                g2d.setColor(getRandomColor(50, 150));

                // 添加字符旋转和扭曲
                AffineTransform originalTransform = g2d.getTransform();
                // 随机旋转 -30 到 30 度
                double rotation = Math.toRadians(random.nextInt(60) - 30D);
                g2d.rotate(rotation, 20D + i * 25, 25);

                // 替代简单的旋转，使用更复杂的变换
                AffineTransform textTransform = new AffineTransform();
                textTransform.shear(random.nextFloat() * 0.3 - 0.15, random.nextFloat() * 0.3 - 0.15);
                g2d.setTransform(textTransform);

                // 绘制字符
                g2d.drawString(charStr, 20 + i * 25, 25);

                // 恢复旋转
                g2d.setTransform(originalTransform);
            }
            String code = codeBuilder.toString();

            // 5. 绘制干扰线
            drawInterferenceLines(g2d);

            // 6. 添加噪点（干扰点）
            drawNoise(image);

            // 7. 转换为Base64字符串
            String imageBase64 = convertToBase64(image);

            return new String[]{imageBase64, code};

        } finally {
            g2d.dispose(); // 释放图形资源
        }
    }

    /**
     * 绘制干扰线
     */
    private static void drawInterferenceLines(Graphics2D g2d) {
        Random random = new Random(System.nanoTime());
        for (int i = 0; i < LINE_COUNT; i++) {
            // 设置干扰线颜色（浅色）
            g2d.setColor(getRandomColor(160, 220));

            int x1 = random.nextInt(WIDTH);
            int y1 = random.nextInt(HEIGHT);
            int x2 = random.nextInt(WIDTH);
            int y2 = random.nextInt(HEIGHT);

            // 设置线条粗细
            BasicStroke stroke = new BasicStroke(random.nextFloat() * 1.5f + 0.5f);
            g2d.setStroke(stroke);

            g2d.drawLine(x1, y1, x2, y2);
        }
    }

    /**
     * 添加噪点
     */
    private static void drawNoise(BufferedImage image) {
        Random random = new Random(System.nanoTime());
        for (int i = 0; i < DOT_COUNT; i++) {
            int x = random.nextInt(WIDTH);
            int y = random.nextInt(HEIGHT);
            int rgb = getRandomColor(50, 200).getRGB();
            image.setRGB(x, y, rgb);
        }
    }

    /**
     * 生成随机颜色（在指定范围内）
     */
    private static Color getRandomColor(int low, int high) {
        if (low < 0) low = 0;
        if (high > 255) high = 255;
        Random random = new Random(System.nanoTime());
        int r = low + random.nextInt(high - low);
        int g = low + random.nextInt(high - low);
        int b = low + random.nextInt(high - low);
        return new Color(r, g, b);
    }

    /**
     * 将BufferedImage转换为Base64字符串
     */
    private static String convertToBase64(BufferedImage image) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", baos);
            byte[] imageBytes = baos.toByteArray();
            return Base64.getEncoder().encodeToString(imageBytes);
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to convert image to Base64", e);
        }
    }

    /**
     * 测试方法
     */
    public static void main(String[] args) {
        int count = 50;
        for (int i = 0; i < count; i++) {
            String[] result = CaptchaGeneratorUtils.generateCaptcha();
            String imageBase64 = result[0];
            String code = result[1];

            System.out.println("生成的验证码: " + code);
            System.out.println("Base64图片数据:");
            System.out.println("data:image/png;base64," + imageBase64);

            // 如需保存图片到文件
            try {
                BufferedImage image = ImageIO.read(new ByteArrayInputStream(Base64.getDecoder().decode(imageBase64)));
                ImageIO.write(image, "png", new File("C:\\Users\\Administrator\\Desktop\\captcha\\" + code + ".png"));
                System.out.println("验证码图片已保存为 captcha.png");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

}
