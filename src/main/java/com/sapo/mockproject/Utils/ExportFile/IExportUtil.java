package com.sapo.mockproject.Utils.ExportFile;

public interface IExportUtil {
    <T> void createExcel(Class<T> tClass, java.util.List<T> data, String fileName);
}
