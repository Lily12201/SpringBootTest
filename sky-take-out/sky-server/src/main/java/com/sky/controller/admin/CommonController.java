package com.sky.controller.admin;

import com.sky.constant.MessageConstant;
import com.sky.result.Result;
import com.sky.utils.AliOssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * 通用接口
 */
@RestController
@RequestMapping("/admin/common")
@Slf4j
public class CommonController {
    @Autowired
    private AliOssUtil aliOssUtil;

    @PostMapping("/upload")
    public Result<String> upload(MultipartFile file){
        log.info("文件上传：{}",file.getOriginalFilename());

        try {
            //原始文件名
            String fileName = file.getOriginalFilename();
            //截取后缀.jpg.png
            String extension = fileName.substring(fileName.lastIndexOf("."));
            //UUTD生成新文件名。防止重名覆盖图片
            String newFileName = UUID.randomUUID().toString()+extension;
            //调用工具上传，拿到图片访问地址
            String filePath = aliOssUtil.upload(file.getBytes(),newFileName);
            return Result.success(filePath);

        } catch (Exception e) {
            log.error(MessageConstant.UPLOAD_FAILED,e.getMessage());
        }
        return Result.error(MessageConstant.UPLOAD_FAILED);
    }
}
