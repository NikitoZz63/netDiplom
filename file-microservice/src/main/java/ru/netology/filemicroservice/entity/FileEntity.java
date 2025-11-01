package ru.netology.filemicroservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
@Entity
@Table(name = "files")
public class FileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "filename", nullable = false)
    private String filename;

    @Column(name = "safename", nullable = false)
    private String safeName;

    @Column(name = "filepath", nullable = false)
    private String filepath;

    @Column(name = "size", nullable = false)
    private Long size;

    @Column(name = "user_id", nullable = false)
    private Long userId;


}
