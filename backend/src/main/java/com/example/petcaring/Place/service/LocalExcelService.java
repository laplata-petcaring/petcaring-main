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
public class LocalExcelService {

    private final LocalRepository localRepository;

    public LocalExcelService(LocalRepository localRepository) {
        this.localRepository = localRepository;
    }

    public void saveExcelData(MultipartFile file) throws IOException {
        List<Local> locals = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // 첫 번째 행(헤더) 스킵

                Local local = new Local();

                local.setName(getCellValueAsString(row.getCell(0)));
                local.setCategory(getCellValueAsString(row.getCell(1)));
                local.setAddress(getCellValueAsString(row.getCell(2)));
                local.setUrl(getCellValueAsString(row.getCell(3)));
                local.setLocalName(getCellValueAsString(row.getCell(4)));
                local.setNumber(getCellValueAsInt(row.getCell(5)));
                local.setLatitude(getCellValueAsFloat(row.getCell(6)));
                local.setLongitude(getCellValueAsFloat(row.getCell(7)));
                locals.add(local);
            }
        }

        localRepository.saveAll(locals);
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

    private int getCellValueAsInt(Cell cell) {
        if (cell == null) return 0;
        try {
            return switch (cell.getCellType()) {
                case NUMERIC -> (int) cell.getNumericCellValue();
                case STRING -> Integer.parseInt(cell.getStringCellValue().trim());
                default -> 0;
            };
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private float getCellValueAsFloat(Cell cell) {
        if (cell == null) return 0.0f;
        try {
            return switch (cell.getCellType()) {
                case NUMERIC -> (float) cell.getNumericCellValue();
                case STRING -> Float.parseFloat(cell.getStringCellValue().trim());
                default -> 0.0f;
            };
        } catch (NumberFormatException e) {
            return 0.0f;
        }
    }

}
