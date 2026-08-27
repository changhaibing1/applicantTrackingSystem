package com.recruit.manage.service;

import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;

public interface FileService {

    String uploadFile(MultipartFile file, String directory);

    void downloadFile(String storedPath, String originalName, HttpServletResponse response);
}
