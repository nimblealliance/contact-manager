package com.scm.service;


import org.springframework.web.multipart.MultipartFile;

public interface ImageService {


    String uploadImage(MultipartFile picture);

    String getUrlFromPublicId(String publicId);

}
