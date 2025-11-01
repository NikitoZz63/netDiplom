package ru.netology.filemicroservice.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.netology.filemicroservice.dto.FileInfoDto;
import ru.netology.filemicroservice.entity.FileEntity;

import java.util.List;

@Repository
public interface FileRepository extends JpaRepository<FileEntity, Long> {


    void deleteByUserIdAndFilename(Long userId, String filename);

    @Query("select f.safeName from FileEntity f where f.userId = :userId AND f.filename = :filename")
    String findSafeNameByUserIdAndFilename(@Param("userId") Long userId,
                                           @Param("filename") String filename);

    FileEntity findFileEntitiesByUserIdAndFilename(Long userId, String filename);

    @Query("select new ru.netology.filemicroservice.dto.FileInfoDto(f.filename, f.size)" +
            " from FileEntity f where f.userId = :userId")
    List<FileInfoDto> findAllFileNameAndSize(@Param("userId") Long userId);

    @Query("select new ru.netology.filemicroservice.dto.FileInfoDto(f.filename, f.size)" +
            " from FileEntity f where f.userId = :userId")
    List<FileInfoDto> findLimitFileNameAndSize(@Param("userId") Long userId, Pageable pageable);


}
