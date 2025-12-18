package com.travelvn.tourbookingsytem.controller;

import com.travelvn.tourbookingsytem.service.TemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequiredArgsConstructor
@RequestMapping("/download")
public class TemplateController {
    private final TemplateService templateService;

    @GetMapping("/tourist-group/{tourUnitId}")
    ResponseEntity<byte[]> touristGroupTemplate(@PathVariable("tourUnitId") String tourUnitId) {
        String filename = "Danh sách đoàn khách du lịch " + tourUnitId + ".xlsx";

        // Encode UTF-8 cho filename*
        String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8).replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodedFilename) // dùng filename*
                .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                .body(templateService.downloadTouristGroupTemplate(tourUnitId).toByteArray());
    }
}
