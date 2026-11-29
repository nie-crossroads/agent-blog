package com.blog.dto;

import com.blog.validation.RequiredText;
import lombok.Data;

import java.util.List;

@Data
public class EssaySaveRequest {
    private Long id;
    @RequiredText(message = "请填写内容")
    private String content;
    private Integer status;
    private String ip;
    private String province;
    private String city;
    private String district;
    private List<String> imageUrls;
    private List<ImageSaveItem> images;
}
