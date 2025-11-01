package ru.netology.filemicroservice.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.mockito.Mockito.mockStatic;

@SpringBootTest(classes = FileStorageService.class)


public class FileServiceStorageTest {

    @Autowired
    private FileStorageService fileStorageService;


    @Test
    public void testFileUpload() throws Exception {
        MockMultipartFile testFile = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Привет, мир".getBytes(StandardCharsets.UTF_8)
        );

        Map<String, String> resultOfSave = fileStorageService.saveFile(123123123L, testFile);
        String resultFolder = resultOfSave.get("folder");
        String expected = "./file-microservice/storage/123123123";
        Assertions.assertEquals(expected, resultFolder);
    }

    @Test
    public void testFileDeleteNotFound() {
        IOException ex = Assertions.assertThrows(IOException.class,
                () -> fileStorageService.deleteFile(123456789L, "dfsdfsdfs"));
        Assertions.assertEquals("File not found", ex.getMessage());
    }

    @Test
    public void testDownloadFilePathCorrect() throws IOException {
        Long userId = 1123131L;
        String safeName = "abc.txt";
        Path tempDir = Path.of("./file-microservice/storage/");
        Path expectedPath = tempDir.resolve(userId.toString()).resolve(safeName);

        var mockService = new FileStorageService();
        ReflectionTestUtils.setField(mockService, "uploadDir", tempDir.toString());

        try (MockedStatic<Files> mocked = mockStatic(Files.class)) {
            mocked.when(() -> Files.exists(expectedPath)).thenReturn(true);
            Path result = fileStorageService.downloadFile(userId, safeName);
            Assertions.assertEquals(expectedPath, result);
        }
    }

    @Test
    public void testDownloadFileNotFound() {
        IOException ex = Assertions.assertThrows(IOException.class,
                () -> fileStorageService.downloadFile(123123L, "sfsfdsfd.txt"));
        Assertions.assertEquals("File not found", ex.getMessage());
    }
}
