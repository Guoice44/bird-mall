package com.guoxiaopeng.springboot.module.upload.controller;

import com.guoxiaopeng.springboot.common.constant.Role;
import com.guoxiaopeng.springboot.common.result.ApiResult;
import com.guoxiaopeng.springboot.common.util.ImageStorage;
import com.guoxiaopeng.springboot.security.RequireRole;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 本地图片上传。
 *
 * <p>图片写入后端 upload.dir（默认 D:/uploads），返回 /uploads/products/xxx 这样的相对地址；
 * 前端通过 Vite 的 /uploads 代理访问，因此同一局域网的其它电脑也能看到。
 */
@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
public class ImageUploadController {

    private final ImageStorage imageStorage;

    @PostMapping("/image")
    @RequireRole({Role.MERCHANT, Role.ADMIN})
    public ApiResult<Map<String, String>> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "type", defaultValue = "products") String type) {
        String subDir = switch (type) {
            case "licenses" -> "licenses";
            case "products" -> "products";
            default -> "misc";
        };
        String url = imageStorage.save(file, subDir);
        return ApiResult.ok(Map.of("url", url));
    }
}
