package com.sapo.mockproject.Utils.ExportFile;

import com.sapo.mockproject.Utils.StorageUtil;
import com.sapo.mockproject.shared.domain.exception.AppException;
import com.sapo.mockproject.shared.domain.exception.ExceptionVariable;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FileExportResponseUtil {
    StorageUtil storageUtil;
    HttpServletResponse response;

    public StreamingResponseBody toStreamingResponseBody(String fileName) {
        return outputStream -> {
            File file = new File(this.storageUtil.getPathToResources() + fileName);
            try (outputStream; InputStream inputStream = new FileInputStream(file)) {
                try {
                    response.setStatus(HttpStatus.OK.value());
                    response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + file.getName());
                    response.setHeader(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "*");
                    int bytesRead;
                    byte[] buffer = new byte[1024];
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }
                } catch (Exception e) {
                    log.error("Error while exporting product variants to excel: {}", e.getMessage());
                    throw new AppException(ExceptionVariable.SERVER_INTERNAL_ERROR);
                }
            } catch (Exception e) {
                log.error("Error while closing output stream: {}", e.getMessage());
            } finally {
                if (file.exists()) {
                    boolean deleted = file.delete();
                    if (!deleted) {
                        log.warn("Failed to delete temporary file: {}", file.getAbsolutePath());
                    }
                }
            }
        };
    }
}
