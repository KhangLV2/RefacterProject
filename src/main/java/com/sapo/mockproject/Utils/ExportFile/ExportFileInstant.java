package com.sapo.mockproject.Utils.ExportFile;

import java.util.Map;
import com.sapo.mockproject.contants.ExportType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExportFileInstant {
    ExcelUtil excelUtil;
    CSVUtil csvUtil;

    public Map<String, IExportUtil> getInstant() {
        return Map.of(
                "excel", this.excelUtil,
                "csv", this.csvUtil
        );
    }

    public String getMetadataFile(ExportType exportType) {
        return switch (exportType) {
            case XLS, XLSX -> "excel";
            case CSV -> "csv";
        };
    }
}
