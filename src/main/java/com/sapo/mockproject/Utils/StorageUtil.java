package com.sapo.mockproject.Utils;

import com.sapo.mockproject.shared.domain.exception.AppException;
import com.sapo.mockproject.shared.domain.exception.ExceptionVariable;
import jakarta.servlet.http.HttpServletRequest;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StorageUtil {
    HttpServletRequest httpServletRequest;

    public String uploadFile(MultipartFile avatarFile) {
        BufferedOutputStream bufferedOutputStream = null;
        FileOutputStream fos = null;
        try {
            String fileName = System.currentTimeMillis() + "_" + avatarFile.getOriginalFilename();
            String pathToResources = this.getPathToResources();
            fos = new FileOutputStream(pathToResources + fileName);
            bufferedOutputStream = new BufferedOutputStream(fos);
            bufferedOutputStream.write(avatarFile.getBytes());
            bufferedOutputStream.flush();
            return fileName;
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new AppException(ExceptionVariable.SERVER_INTERNAL_ERROR);
        } finally {
            try {
                if (bufferedOutputStream != null) {
                    bufferedOutputStream.close();
                }
                if (fos != null) {
                    fos.close();
                }
            } catch (Exception e) {
                log.error(e.getMessage());
            }
        }
    }

    public String getImageUrl(String fileName) {
        String host = this.httpServletRequest.getServerName();
        int port = this.httpServletRequest.getServerPort();
        String contextPath = this.httpServletRequest.getContextPath();
        String scheme = this.httpServletRequest.getScheme();
        String baseUrl = scheme + "://" + host + ":" + port + contextPath + "/uploads/";
        return baseUrl + fileName;
    }

    public boolean deleteImage(String fileName) {
        // check image get from google
        if (fileName.contains("https://") || fileName.contains("http://")) {
            return true;
        }
        String pathToResources = this.getPathToResources();
        File file = new File(pathToResources + fileName);
        return file.delete();
    }

    public String getPathToResources() {
        String userDir = System.getProperty("user.dir");
        return userDir + File.separator + "uploads" + File.separator;
    }
}
