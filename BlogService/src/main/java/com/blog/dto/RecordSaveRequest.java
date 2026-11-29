package com.blog.dto;

import com.blog.validation.RequiredText;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class RecordSaveRequest {
    private Long id;
    @NotNull(message = "请选择分类")
    private Long categoryId;
    @NotNull(message = "请填写发生时间")
    private Integer happenTime;
    @RequiredText(message = "请填写内容")
    private String content;
    private Integer status;
    private List<String> imageUrls;
    private List<ImageSaveItem> images;
}
