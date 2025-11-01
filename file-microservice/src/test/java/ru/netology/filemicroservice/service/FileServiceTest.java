package ru.netology.filemicroservice.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mock.web.MockMultipartFile;
import ru.netology.filemicroservice.dto.FileDownloadDto;
import ru.netology.filemicroservice.repository.FileRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.mockito.Mockito.mockStatic;

@SpringBootTest(classes = FileStorageService.class)
public class FileServiceTest {

    protected Long userId = 123123L;
    protected String fileName = "text.txt";
    @InjectMocks
    private FileService fileService;
    @Mock
    private FileRepository repository;
    @Mock
    private FileStorageService fileStorageService;

    @Test
    public void uploadTestException() {
        MockMultipartFile testFile = new MockMultipartFile(
                "file",
                "null",
                "text/plain",
                new byte[0]
        );

        IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class,
                () -> fileService.upload(userId, testFile));
        Assertions.assertEquals("Error input data", ex.getMessage());
    }

    @Test
    public void deleteTestException() {
        IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class,
                () -> fileService.delete(userId, fileName));
        Assertions.assertEquals("Safe name not found", ex.getMessage());
    }

    @Test
    public void downloadTestReturnFileDownloadDto() throws IOException {
        String contentType = "text/csv";
        Path folder = Path.of("./file-microservice/storage/").resolve(userId.toString()).resolve(fileName);

        Mockito.when(repository.findSafeNameByUserIdAndFilename(userId, fileName))
                .thenReturn("qweqwe2");
        Mockito.when(fileStorageService.downloadFile(userId, "qweqwe2"))
                .thenReturn(folder);

        try (MockedStatic<Files> filesMocked = mockStatic(Files.class)) {
            filesMocked.when(() -> Files.probeContentType(folder))
                    .thenReturn(contentType);

            FileDownloadDto expectedDto = new FileDownloadDto(contentType, new FileSystemResource(folder));
            FileDownloadDto actualDto = fileService.download(userId, fileName);

            Assertions.assertEquals(expectedDto, actualDto);
        }
    }

    @Test
    public void downloadTestIllegalArgumentException() {
        IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class,
                () -> fileService.download(userId, fileName));
        Assertions.assertEquals("Safe name not found", ex.getMessage());
    }

    @Test
    public void editFileNameIllegalArgumentException() {
        String newFileName = "dfsdfs.txt";
        IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class,
                () -> fileService.editFileName(userId, fileName, newFileName));
        Assertions.assertEquals("Filename not found", ex.getMessage());
    }

    @Test
    public void getAllFilesIllegalStateException() {
        Mockito.when(repository.findAllFileNameAndSize(userId))
                .thenReturn(null);
        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class,
                () -> fileService.getAllFiles(userId, null));
        Assertions.assertEquals("Unexpected repository result", ex.getMessage());
    }

    @Test
    public void getAllFilesIllegalArgumentException() {
        IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class,
                () -> fileService.getAllFiles(userId, -10));
        Assertions.assertEquals("Limit must be greater than zero", ex.getMessage());
    }

}


    
