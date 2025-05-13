package com.example.petcaring.chat.service;

import com.example.petcaring.Place.domain.Local;
import com.example.petcaring.chat.domain.Supplement;
import com.example.petcaring.chat.repository.SupplementRepository;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class SupplementExcelService {
    private final SupplementRepository supplementRepository;

    public void saveExcelData(MultipartFile file) throws IOException {
        List<Supplement> supplements = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // 첫 번째 행(헤더) 스킵

                Supplement supplement = new Supplement();

                supplement.setName(getCellValueAsString(row.getCell(0)));
                supplement.setUrl(getCellValueAsString(row.getCell(1)));
                supplement.setContent(getCellValueAsString(row.getCell(2)));
                supplement.setPet_type(getCellValueAsString(row.getCell(3)));
                supplement.setDisease(getCellValueAsString(row.getCell(4)));

                supplements.add(supplement);
            }
        }

        supplementRepository.saveAll(supplements);
    }

    // 문자열(String) 변환 (널 체크 포함)
    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        try {
            switch (cell.getCellType()) {
                case STRING:
                    return cell.getStringCellValue();
                case NUMERIC:
                    return String.valueOf((int) cell.getNumericCellValue()); // 소수점 제거
                case BOOLEAN:
                    return String.valueOf(cell.getBooleanCellValue());
                case FORMULA:
                    return cell.getCellFormula();
                default:
                    return "";
            }
        } catch (Exception e) {
            return "";
        }
    }
}
