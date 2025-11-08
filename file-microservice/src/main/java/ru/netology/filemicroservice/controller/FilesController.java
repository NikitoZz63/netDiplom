package ru.netology.filemicroservice.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.netology.filemicroservice.dto.EditFileNameRequest;
import ru.netology.filemicroservice.dto.FileDownloadDto;
import ru.netology.filemicroservice.dto.FileInfoDto;
import ru.netology.filemicroservice.entity.FileEntity;
import ru.netology.filemicroservice.service.FileService;

import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
public class FilesController {

    private final FileService service;

    @PostMapping("/file")
    public ResponseEntity<String> upload(@RequestHeader("x-user-id") Long userId,
                                         @RequestParam("file") MultipartFile file) throws IOException {
        service.upload(userId, file);
        log.info("Upload file");
        return ResponseEntity.ok("Success upload");
    }


    @DeleteMapping("/file")
    public ResponseEntity<String> delete(@RequestHeader("x-user-id") Long userId,
                                         @RequestParam("filename") String fileName) throws IOException {
        service.delete(userId, fileName);
        log.info("Del file");
        return ResponseEntity.ok("Success deleted");
    }

    @GetMapping("/file")
    public ResponseEntity<Resource> download(@RequestHeader("x-user-id") Long userId,
                                             @RequestParam("filename") String fileName) throws IOException {
        FileDownloadDto fileDownloadDto = service.download(userId, fileName);
        Resource file = fileDownloadDto.fileResource();
        String contentType = fileDownloadDto.contentType();

        log.info("Download file");
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(file);
    }


    @PutMapping("/file")
    public ResponseEntity<String> editFileName(@RequestHeader("x-user-id") Long userId,
                                               @RequestParam("filename") String fileName,
                                               @RequestBody EditFileNameRequest request) {
        service.editFileName(userId, fileName, request.filename());

        log.info("Rename file");
        return ResponseEntity.ok("Success rename");
    }


    @GetMapping("/list")
    public ResponseEntity<List<FileInfoDto>> getAllFiles(@RequestHeader("x-user-id") Long userId,
                                                         @RequestParam(required = false) Integer limit) {

        List<FileEntity> files = service.getAllFiles(userId, limit);
        List<FileInfoDto> dtoList = files.stream()
                        .map(file -> new FileInfoDto(file.getFilename(), file.getSize()))
                        .toList();

        log.info("Get all file");
        return ResponseEntity.ok(dtoList);
    }

}
