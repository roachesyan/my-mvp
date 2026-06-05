package com.example.service;

import com.example.service.impl.LocalFileStorageService;
import org.junit.jupiter.api.*;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("StorageService 测试")
class StorageServiceTest {

    private static final String TEST_UPLOAD_DIR = "./test-uploads";
    private static final String TEST_THUMB_DIR = "./test-uploads/thumbnails";
    private LocalFileStorageService storageService;

    @BeforeEach
    void setUp() {
        storageService = new LocalFileStorageService(TEST_UPLOAD_DIR, TEST_THUMB_DIR);
    }

    @AfterEach
    void cleanup() throws Exception {
        deleteRecursively(Path.of(TEST_UPLOAD_DIR));
    }

    @Test
    @DisplayName("应该能存储并加载文件")
    void shouldStoreAndLoad() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.txt", "text/plain", "hello world".getBytes());

        String path = storageService.store(file, "2026/test.txt");
        assertThat(path).isEqualTo("2026/test.txt");

        Resource resource = storageService.load(path);
        assertThat(resource).isNotNull();
        assertThat(resource.exists()).isTrue();

        String content = new String(resource.getInputStream().readAllBytes());
        assertThat(content).isEqualTo("hello world");
    }

    @Test
    @DisplayName("应该能删除已存储的文件")
    void shouldDeleteStoredFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "delete.txt", "text/plain", "to-delete".getBytes());

        String path = storageService.store(file, "delete-test.txt");
        boolean deleted = storageService.delete(path);
        assertThat(deleted).isTrue();

        Resource resource = storageService.load(path);
        assertThat(resource).isNull();
    }

    private void deleteRecursively(Path path) throws Exception {
        if (Files.exists(path)) {
            Files.walk(path)
                    .sorted((a, b) -> b.compareTo(a))
                    .map(Path::toFile)
                    .forEach(File::delete);
        }
    }
}
