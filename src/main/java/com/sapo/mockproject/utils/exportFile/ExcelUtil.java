package com.sapo.mockproject.utils.exportFile;

import com.sapo.mockproject.utils.StorageUtil;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import com.sapo.mockproject.shared.domain.exception.AppException;
import com.sapo.mockproject.shared.domain.exception.ExceptionVariable;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.BuiltinFormats;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExcelUtil implements IExportUtil {
    StorageUtil storageUtil;
    ExportFileReflectUtil exportFileReflectUtil;

    @Override
    public <T> void createExcel(Class<T> tClass, List<T> data, String fileName) {
        Workbook workbook = null;
        OutputStream outputStream = null;
        BufferedOutputStream bufferedOutputStream = null;
        try {
            workbook = this.getWorkBook(fileName);
            Sheet sheet = workbook.createSheet();
            Map<String, String> headerNames = this.exportFileReflectUtil.getHeaderName(tClass);
            int rowIndex = 0;
            this.writeDataToExcel(sheet, data, rowIndex, tClass, headerNames);
            this.createHeaderFile(sheet, rowIndex, headerNames);
            String pathToResources = this.storageUtil.getPathToResources();
            outputStream = new FileOutputStream(pathToResources + fileName);
            bufferedOutputStream = new BufferedOutputStream(outputStream);
            workbook.write(bufferedOutputStream);
        } catch (IOException | IllegalAccessException | InvocationTargetException | InstantiationException e) {
            log.error("Error while creating excel file: {}", e.getMessage());
            throw new AppException(ExceptionVariable.SERVER_INTERNAL_ERROR);
        } finally {
            try {
                if (workbook != null) {
                    workbook.close();
                }
                if (bufferedOutputStream != null) {
                    bufferedOutputStream.close();
                }
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (IOException e) {
                log.error("Error while closing resources: {}", e.getMessage());
            }
        }
    }

    private Workbook getWorkBook(String fileName) {
        if (fileName.endsWith(".xlsx")) {
            XSSFWorkbook xssfWorkbook = new XSSFWorkbook();
            xssfWorkbook.getProperties().getCoreProperties().setCreator("Sapo");
            return xssfWorkbook;
        } else if (fileName.endsWith(".xls")) {
            HSSFWorkbook hssfWorkbook = new HSSFWorkbook();
            hssfWorkbook.createInformationProperties();
            hssfWorkbook.getDocumentSummaryInformation().setCompany("Sapo");
            hssfWorkbook.getDocumentSummaryInformation().setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            hssfWorkbook.getSummaryInformation().setTitle("Sapo");
            hssfWorkbook.getDocumentSummaryInformation().setApplicationVersion(1);
            return hssfWorkbook;
        }
        throw new AppException(ExceptionVariable.META_TYPE_OF_FILE_NOT_SUPPORT);
    }

    private <T> void writeDataToExcel(Sheet sheet, List<T> data, int rowIndex, Class<T> tClass, Map<String, String> headerNames) throws IllegalAccessException {
        for (T item : data) {
            Row row = sheet.createRow(++rowIndex);
            Map<String, ExportFileReflectUtil.TypeOfValue> values = this.exportFileReflectUtil.getValue(tClass, item);
            int i = 0;
            for (Map.Entry<String, String> entry : headerNames.entrySet()) {
                ExportFileReflectUtil.TypeOfValue value = values.get(entry.getKey());
                if (StringUtils.hasText(value.getValue())) {
                    Cell cell = row.createCell(i);
                    if (value.getIsEnum()) {
                        this.setValueForCell(sheet, cell, value.getValue(), String.class.getTypeName());
                    } else {
                        this.setValueForCell(sheet, cell, value.getValue(), value.getTypeName());
                    }
                }
                i++;
            }
        }
    }

    private void createHeaderFile(Sheet sheet, int rowIndex, Map<String, String> headerNames) throws IllegalAccessException, InvocationTargetException, InstantiationException {
        Row headerRow = sheet.createRow(rowIndex);
        CellStyle headerCellStyle = this.createStyleForHeader(sheet);
        int index = 0;
        for (Map.Entry<String, String> entry : headerNames.entrySet()) {
            Cell cell = headerRow.createCell(index);
            cell.setCellValue(entry.getValue());
            cell.setCellStyle(headerCellStyle);
            sheet.autoSizeColumn(index);
            index++;
        }
    }

    private CellStyle createStyleForHeader(Sheet sheet) {
        Font font = sheet.getWorkbook().createFont();
        font.setFontName("Times New Roman");
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        font.setColor(IndexedColors.BLACK.getIndex());
        CellStyle cellStyle = sheet.getWorkbook().createCellStyle();
        cellStyle.setFont(font);
        cellStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex());
        cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        return cellStyle;
    }

    public void setValueForCell(Sheet sheet, Cell cell, String value, String typeName) {
        CellStyle cellStyle = sheet.getWorkbook().createCellStyle();
        cellStyle.setDataFormat((short) BuiltinFormats.getBuiltinFormat("#,##0.00"));
        if (typeName.equalsIgnoreCase(Integer.class.getTypeName())) {
            cell.setCellValue(Integer.parseInt(value));
            cell.setCellStyle(cellStyle);
        } else if (typeName.equalsIgnoreCase(Double.class.getTypeName())) {
            cell.setCellValue(Double.parseDouble(value));
            cell.setCellStyle(cellStyle);
        } else if (typeName.equalsIgnoreCase(Long.class.getTypeName())) {
            cell.setCellValue(Long.parseLong(value));
            cell.setCellStyle(cellStyle);
        } else if (typeName.equalsIgnoreCase(Float.class.getTypeName())) {
            cell.setCellValue(Float.parseFloat(value));
            cell.setCellStyle(cellStyle);
        } else if (typeName.equalsIgnoreCase(Boolean.class.getTypeName())) {
            cell.setCellValue(Boolean.parseBoolean(value));
            cell.setCellStyle(cellStyle);
        } else if (typeName.equalsIgnoreCase(BigDecimal.class.getTypeName())) {
            cell.setCellValue(new BigDecimal(value).doubleValue());
            cell.setCellStyle(cellStyle);
        } else if (typeName.equalsIgnoreCase(Instant.class.getTypeName())) {
            // https://stackoverflow.com/a/70121421/24919549
            cell.setCellValue(LocalDateTime.parse(value, DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
            CellStyle dateTimeCellStyle = sheet.getWorkbook().createCellStyle();
            cellStyle.setDataFormat(sheet.getWorkbook().getCreationHelper().createDataFormat().getFormat("dd/MM/yyyy HH:mm:ss"));
            cell.setCellStyle(dateTimeCellStyle);
        } else {
            cell.setCellValue(StringUtils.hasText(value) ? value : "");
        }
    }
}
