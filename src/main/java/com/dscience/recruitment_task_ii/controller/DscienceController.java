package com.dscience.recruitment_task_ii.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/dscience")
public class DscienceController {

    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}$";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);
    private final Map<String, String> fileStorage = new HashMap<>();
    private final Map<String, Boolean> jobStatus = new HashMap<>();

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "File is empty"));
            }

            String fileId = UUID.randomUUID().toString();
            jobStatus.put(fileId, false); // Mark job as in progress
            
            String processedContent = processCSV(file.getInputStream());
            fileStorage.put(fileId, processedContent);
            jobStatus.put(fileId, true); // Mark job as completed

            return ResponseEntity.ok(Map.of("id", fileId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<?> download(@PathVariable String id) {
        if (!fileStorage.containsKey(id)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Invalid ID"));
        }

        if (!jobStatus.getOrDefault(id, false)) {
            return ResponseEntity.status(HttpStatus.LOCKED).body(Map.of("error", "Job in progress"));
        }

        byte[] fileContent = fileStorage.get(id).getBytes();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"data.csv\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(fileContent.length)
                .body(fileContent);
    }

    private String processCSV(InputStream inputStream) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        StringBuilder result = new StringBuilder();
        String line;
        boolean isHeader = true;

        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) {
                continue;
            }

            if (isHeader) {
                result.append(line).append(",hasEmail\n");
                isHeader = false;
            } else {
                boolean hasEmail = hasValidEmail(line);
                result.append(line).append(",").append(hasEmail).append("\n");
            }
        }
        return result.toString();
    }

    private boolean hasValidEmail(String row) {
        String[] fields = row.split(",");
        for (String field : fields) {
            if (EMAIL_PATTERN.matcher(field.trim()).matches()) {
                return true;
            }
        }
        return false;
    }

}