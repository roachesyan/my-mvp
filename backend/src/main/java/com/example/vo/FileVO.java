package com.example.vo;

import com.example.entity.File;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class FileVO {

    private Long id;
    private Long folderId;
    private String originalName;
    private String thumbnailPath;
    private String filePath;
    private Long fileSize;
    private String mimeType;
    private Integer width;
    private Integer height;
    private Long userId;
    private LocalDateTime createdAt;

    /** 回收站额外字段 */
    private LocalDateTime deletedAt;
    private Integer remainDays;

    public static FileVO from(File file) {
        return FileVO.builder()
                .id(file.getId())
                .folderId(file.getFolderId())
                .originalName(file.getOriginalName())
                .thumbnailPath(file.getThumbnailPath())
                .filePath(file.getFilePath())
                .fileSize(file.getFileSize())
                .mimeType(file.getMimeType())
                .width(file.getWidth())
                .height(file.getHeight())
                .userId(file.getUserId())
                .createdAt(file.getCreatedAt())
                .build();
    }
}
