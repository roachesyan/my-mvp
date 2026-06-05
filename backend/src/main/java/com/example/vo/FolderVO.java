package com.example.vo;

import com.example.entity.Folder;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class FolderVO {

    private Long id;
    private Long parentId;
    private String name;
    private Long userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FolderVO from(Folder folder) {
        return FolderVO.builder()
                .id(folder.getId())
                .parentId(folder.getParentId())
                .name(folder.getName())
                .userId(folder.getUserId())
                .createdAt(folder.getCreatedAt())
                .updatedAt(folder.getUpdatedAt())
                .build();
    }
}
