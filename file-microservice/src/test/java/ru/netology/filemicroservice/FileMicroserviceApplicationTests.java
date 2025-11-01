package ru.netology.filemicroservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import ru.netology.filemicroservice.service.FileStorageService;

@SpringBootTest(classes = FileStorageService.class)
class FileMicroserviceApplicationTests {

    @Test
    void contextLoads() {
    }

}
