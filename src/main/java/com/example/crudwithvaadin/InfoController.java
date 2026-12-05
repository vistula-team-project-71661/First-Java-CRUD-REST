package com.example.crudwithvaadin;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InfoController {

    @GetMapping("/api/info")
    public ApplicationInfo info() {
        return new ApplicationInfo(71661, "First-Java-CRUD-REST", "0.0.1-SNAPSHOT");
    }

    public record ApplicationInfo(int studentId, String applicationName, String version) {
    }
}
