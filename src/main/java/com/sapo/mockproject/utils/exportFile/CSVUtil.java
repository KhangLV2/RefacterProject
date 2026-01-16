package com.sapo.mockproject.utils.exportFile;


import com.sapo.mockproject.utils.StorageUtil;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.sapo.mockproject.shared.domain.exception.AppException;
import com.sapo.mockproject.shared.domain.exception.ExceptionVariable;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CSVUtil implements IExportUtil {
    ExportFileReflectUtil exportFileReflectUtil;
    StorageUtil storageUtil;

    @Override
    public <T> void createExcel(Class<T> tClass, List<T> data, String fileName) {
        OutputStream outputStream = null;
        OutputStreamWriter outputStreamWriter = null;
        BufferedWriter bufferedWriter = null;
        try {
            Map<String, String> headerNames = this.exportFileReflectUtil.getHeaderName(tClass);
            String pathToResources = this.storageUtil.getPathToResources();
            outputStream = new FileOutputStream(pathToResources + fileName);
            outputStreamWriter = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
            bufferedWriter = new BufferedWriter(outputStreamWriter);
            StringBuilder headerLine = this.writeHeaderFile(headerNames);
            StringBuilder dataLines = this.writeDataToCSV(tClass, data, headerNames);
            headerLine.append(dataLines);
            bufferedWriter.write(headerLine.toString());
            bufferedWriter.flush();
        } catch (Exception e) {
            log.info(e.getMessage());
            throw new AppException(ExceptionVariable.SERVER_INTERNAL_ERROR);
        } finally {
            try {
                if (bufferedWriter != null) {
                    bufferedWriter.close();
                }
                if (outputStreamWriter != null) {
                    outputStreamWriter.close();
                }
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (IOException e) {
                log.error("Error write csv file: {}", e.getMessage());
            }
        }
    }

    private StringBuilder writeHeaderFile(Map<String, String> headerNames) {
        StringBuilder header = new StringBuilder(String.join(",", headerNames.values()));
        header.append("\n");
        return header;
    }

    private <T> StringBuilder writeDataToCSV(Class<T> tClass, List<T> data, Map<String, String> headerNames) throws IllegalAccessException {
        StringBuilder dataLines = new StringBuilder();
        for (T item : data) {
            List<String> values = new ArrayList<>();
            Map<String, ExportFileReflectUtil.TypeOfValue> valueItem = this.exportFileReflectUtil.getValue(tClass, item);
            for (String fieldName : headerNames.keySet()) {
                values.add(StringUtils.hasText(valueItem.get(fieldName).getValue()) ? valueItem.get(fieldName).getValue() : "");
            }
            dataLines.append(String.join(",", values));
            dataLines.append("\n");
        }
        return dataLines;
    }
}
