package com.example.petcaring.nutrient.service;

import com.example.petcaring.nutrient.domain.Nutrient;
import com.example.petcaring.nutrient.repository.NutrientRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExcelService {

    private final NutrientRepository nutrientRepository;

    public ExcelService(NutrientRepository nutrientRepository) {
        this.nutrientRepository = nutrientRepository;
    }

    public void saveExcelData(MultipartFile file) throws IOException {
        List<Nutrient> nutrients = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // 첫 번째 행(헤더) 스킵

                Nutrient nutrient = new Nutrient();

                // name (String)
                nutrient.setName(getCellValueAsString(row.getCell(0)));

                // content (String)
                nutrient.setContent(getCellValueAsString(row.getCell(1)));

                // kcal (Integer)
                nutrient.setKcal(getCellValueAsInt(row.getCell(2)));

                // water, protein, fat, carbohydrate, sugar, dietary_fiber (Float)
                nutrient.setWater(getCellValueAsFloat(row.getCell(3)));
                nutrient.setProtein(getCellValueAsFloat(row.getCell(4)));
                nutrient.setFat(getCellValueAsFloat(row.getCell(5)));
                nutrient.setCarbohydrate(getCellValueAsFloat(row.getCell(6)));
                nutrient.setSugar(getCellValueAsFloat(row.getCell(7)));
                nutrient.setDietary_fiber(getCellValueAsFloat(row.getCell(8)));

                // calcium, sodium, vitamin (Integer)
                nutrient.setCalcium(getCellValueAsInt(row.getCell(9)));
                nutrient.setSodium(getCellValueAsInt(row.getCell(10)));
                nutrient.setVitamin(getCellValueAsInt(row.getCell(11)));
                nutrient.setPotassium(getCellValueAsFloat(row.getCell(12)));
                nutrients.add(nutrient);
            }
        }

        nutrientRepository.saveAll(nutrients);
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

    // 정수(Integer) 변환 (널 체크 포함)
    private int getCellValueAsInt(Cell cell) {
        if (cell == null) return 0;
        try {
            return switch (cell.getCellType()) {
                case NUMERIC -> (int) cell.getNumericCellValue();
                case STRING -> Integer.parseInt(cell.getStringCellValue().trim());
                default -> 0;
            };
        } catch (NumberFormatException e) {
            return 0; // 변환 실패 시 기본값 0 반환
        }
    }

    // 실수(Float) 변환 (널 체크 포함)
    private float getCellValueAsFloat(Cell cell) {
        if (cell == null) return 0.0f;
        try {
            return switch (cell.getCellType()) {
                case NUMERIC -> (float) cell.getNumericCellValue();
                case STRING -> Float.parseFloat(cell.getStringCellValue().trim());
                default -> 0.0f;
            };
        } catch (NumberFormatException e) {
            return 0.0f; // 변환 실패 시 기본값 0.0 반환
        }
    }
}
