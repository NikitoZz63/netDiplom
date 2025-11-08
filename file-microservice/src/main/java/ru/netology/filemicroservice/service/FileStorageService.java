package ru.netology.filemicroservice.service;

import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class FileStorageService {

    @Value("${storage.path}")
    private String uploadDir;

    public Map<String, String> saveFile(Long userId, MultipartFile file) throws IOException {
        if (file.isEmpty()) throw new IllegalArgumentException("File empty");

        String ext = FilenameUtils.getExtension(file.getOriginalFilename());
        String safeName = UUID.randomUUID() + "." + ext;
        Path folder = Paths.get(uploadDir, userId.toString());
        Files.createDirectories(folder);
        Path filePath = folder.resolve(safeName).toAbsolutePath();

        if (!Files.isWritable(folder)) {
            throw new IOException("No rights to write to the folder: " + folder.toAbsolutePath());
        }

        file.transferTo(filePath.toFile());
        Map<String, String> result = new HashMap<>();
        result.put("safeName", safeName);
        result.put("folder", folder.toString());

        return result;
    }

    public void deleteFile(Long userId, String safeName) throws IOException {
        try {
            Path folder = Paths.get(uploadDir, userId.toString(), safeName);
            Files.delete(folder);
        } catch (NoSuchFileException e) {
            throw new IOException("File not found");
        } catch (IOException e) {
            throw new IOException("Error deleting file", e);
        }
    }

    public Path downloadFile(Long userId, String safeName) throws IOException {
        Path folder = Paths.get(uploadDir, userId.toString(), safeName);
        if (!Files.exists(folder)) {
            throw new IOException("File not found");
        }
        return folder;
    }

}
