package com.example.petcaring.Place.controller;

import com.example.petcaring.Place.service.LocalExcelService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/place/excel")
public class LocalExcelController {

    private final LocalExcelService localExcelService;

    public LocalExcelController(LocalExcelService localExcelService) {
        this.localExcelService = localExcelService;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadExcel(@RequestParam("file") MultipartFile file) {
        try {
            localExcelService.saveExcelData(file);
            return ResponseEntity.ok("엑셀 데이터가 성공적으로 저장되었습니다.");
        } catch (IOException e) {
            return ResponseEntity.status(500).body("파일 처리 중 오류 발생: " + e.getMessage());
        }
    }
}

