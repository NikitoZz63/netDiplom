package ru.netology.filemicroservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.netology.filemicroservice.dto.FileDownloadDto;
import ru.netology.filemicroservice.dto.FileInfoDto;
import ru.netology.filemicroservice.entity.FileEntity;
import ru.netology.filemicroservice.repository.FileRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FileService {

    private final FileRepository repository;
    private final FileStorageService fileStorageService;

    public void upload(Long userId, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Error input data");
        }

        Map<String, String> resultOfSave = fileStorageService.saveFile(userId, file);

        FileEntity fileEntity = new FileEntity();
        fileEntity.setFilename(file.getOriginalFilename());
        fileEntity.setSafeName(resultOfSave.get("safeName"));
        fileEntity.setFilepath(resultOfSave.get("folder"));
        fileEntity.setSize(file.getSize());
        fileEntity.setUserId(userId);

        repository.save(fileEntity);
    }

    @Transactional
    public void delete(Long userId, String fileName) throws IOException {
        String safeName = repository.findSafeNameByUserIdAndFilename(userId, fileName);
        if (safeName != null) {
            fileStorageService.deleteFile(userId, safeName);
            repository.deleteByUserIdAndFilename(userId, fileName);
        } else {
            throw new IllegalArgumentException("Safe name not found");
        }
    }

    public FileDownloadDto download(Long userId, String fileName) throws IOException {
        String safeName = repository.findSafeNameByUserIdAndFilename(userId, fileName);
        if (safeName != null) {
            Path folder = fileStorageService.downloadFile(userId, safeName);
            String contentType = Files.probeContentType(folder);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            return new FileDownloadDto(contentType, new FileSystemResource(folder));
        } else {
            throw new IllegalArgumentException("Safe name not found");
        }
    }

    public void editFileName(Long userId, String fileName, String newFileName) {
        FileEntity fileEntity = repository.findFileEntitiesByUserIdAndFilename(userId, fileName);
        System.out.println("fileEntity = " + fileEntity);

        if (fileEntity == null) {
            throw new IllegalArgumentException("Filename not found");
        }

        fileEntity.setFilename(newFileName);
        repository.save(fileEntity);
    }

    public List<FileInfoDto> getAllFiles(Long userId, Integer limit) {
        if (limit == null) {
            List<FileInfoDto> result = repository.findAllFileNameAndSize(userId);
            if (result == null) {
                throw new IllegalStateException("Unexpected repository result");
            }
            return result;
        } else if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than zero");
        }

        org.springframework.data.domain.Pageable pageable = PageRequest.of(0, limit);
        List<FileInfoDto> result = repository.findLimitFileNameAndSize(userId, pageable);
        if (result == null) {
            throw new IllegalStateException("Unexpected repository result");
        }
        return result;
    }
}
