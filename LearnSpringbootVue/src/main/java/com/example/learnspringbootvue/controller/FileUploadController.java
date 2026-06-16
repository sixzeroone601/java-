package com.example.learnspringbootvue.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Objects;

@RestController
public class FileUploadController {
    @PostMapping("/upload")
    public String upload(String nickname, MultipartFile photo, HttpServletRequest request) throws IOException {
        System.out.println("昵称：" + nickname);
        System.out.println("文件名：" + photo.getOriginalFilename());
        System.out.println("文件大小：" + photo.getSize());
        System.out.println("文件类型：" + photo.getContentType());

        String path = request.getServletContext().getRealPath("/upload");
        System.out.println("保存路径：" + path);
        saveFile(photo, path);
        return "上传成功！";
    }

    private void saveFile(MultipartFile photo, String path) throws IOException {
        File dir = new File(path);
        // 判断目录是否存在，不存在则创建
        if (!dir.exists()) {
            dir.mkdir();
        }
        // 创建文件(确保文件名不为空)
        File file = new File(dir, Objects.requireNonNull(photo.getOriginalFilename(),"上传的文件没有文件名"));
        photo.transferTo(file);
    }
}
