package com.example.petcaring.Place.service;

import com.example.petcaring.Place.domain.Local;
import com.example.petcaring.Place.repository.LocalRepository;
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
public class ExcelService {

    private final LocalRepository localRepository;

    public ExcelService(LocalRepository localRepository) {
        this.localRepository = localRepository;
    }

    public void saveExcelData(MultipartFile file) throws IOException {
        List<Local> locals = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // 첫 번째 행(헤더) 스킵

                Local local = new Local();

                // localName (String)
                local.setLocalName(getCellValueAsString(row.getCell(0)));

                // placeName (String)
                local.setPlaceName(getCellValueAsString(row.getCell(1)));

                // address (String)
                local.setAddress(getCellValueAsString(row.getCell(2)));

                // url (String)
                local.setUrl(getCellValueAsString(row.getCell(3)));

                locals.add(local);
            }
        }

        localRepository.saveAll(locals);
    }

    // 문자열(String) 변환 (널 체크 포함)
    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf(cell.getNumericCellValue()); // 숫자 → 문자열 변환
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> "";
        };
    }
}
