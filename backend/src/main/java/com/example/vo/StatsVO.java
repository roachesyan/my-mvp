package com.example.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class StatsVO {

    private long totalFiles;
    private long totalStorage;
    private long todayUploads;
    private Long todayNewUsers;
    private List<TopUser> topUsers;

    @Data
    @Builder
    public static class TopUser {
        private Long userId;
        private String username;
        private String nickname;
        private long fileCount;
        private long storageUsed;
    }
}
