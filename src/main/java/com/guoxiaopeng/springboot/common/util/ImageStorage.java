package com.guoxiaopeng.springboot.common.util;

import com.guoxiaopeng.springboot.common.exception.BizException;
import com.guoxiaopeng.springboot.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * 图片本地存储（头像、商品图）。
 *
 * <p>修复点：
 * <ul>
 *   <li>目录、访问前缀可配置，不再写死 {@code D:/uploads} 与 {@code http://localhost:8080}；</li>
 *   <li>按扩展名白名单校验，防止上传 jsp/php 等可执行文件；</li>
 *   <li>文件名随机化，避免同名覆盖与中文路径问题。</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ImageStorage {

    private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp", "bmp");
    private static final String AVATAR_SUB_DIR = "avatars";

    private final AppProperties properties;

    /** 保存头像，返回可访问的相对 URL，例如 /uploads/avatars/xxx.png */
    public String saveAvatar(MultipartFile file) {
        return save(file, AVATAR_SUB_DIR);
    }

    public String save(MultipartFile file, String subDir) {
        if (file == null || file.isEmpty()) {
            throw BizException.badRequest("上传文件不能为空");
        }
        long maxBytes = (long) properties.getUpload().getMaxSizeMb() * 1024 * 1024;
        if (file.getSize() > maxBytes) {
            throw BizException.badRequest("图片大小不能超过 " + properties.getUpload().getMaxSizeMb() + "MB");
        }
        String original = StringUtils.getFilename(file.getOriginalFilename());
        String ext = original != null && original.contains(".")
                ? original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT)
                : "";
        if (!ALLOWED_EXT.contains(ext)) {
            throw BizException.badRequest("仅支持 jpg / jpeg / png / gif / webp / bmp 格式的图片");
        }
        String contentType = file.getContentType();
        // 部分客户端（PowerShell、curl）默认用 application/octet-stream，扩展名白名单已经足够兜底
        if (contentType != null
                && !contentType.startsWith("image/")
                && !"application/octet-stream".equalsIgnoreCase(contentType)) {
            throw BizException.badRequest("仅支持图片文件");
        }

        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path dir = Paths.get(properties.getUpload().getDir(), subDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(dir);
            Path target = dir.resolve(fileName);
            file.transferTo(target.toFile());
            log.info("图片已保存: {}", target);
        } catch (IOException e) {
            log.error("图片保存失败", e);
            throw new BizException(500, "图片保存失败，请稍后重试");
        }
        String prefix = properties.getUpload().getUrlPrefix();
        if (!prefix.startsWith("/")) {
            prefix = "/" + prefix;
        }
        return prefix + "/" + subDir + "/" + fileName;
    }
}
