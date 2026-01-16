package com.sapo.mockproject.utils.exportFile;

public interface IExportUtil {
    <T> void createExcel(Class<T> tClass, java.util.List<T> data, String fileName);
}
