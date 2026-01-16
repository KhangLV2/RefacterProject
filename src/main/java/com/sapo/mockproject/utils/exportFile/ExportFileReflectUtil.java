package com.sapo.mockproject.utils.exportFile;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ExportFileReflectUtil {
    public <T> Map<String, String> getHeaderName(Class<T> tClass) throws InvocationTargetException, InstantiationException, IllegalAccessException {
        Field[] fields = tClass.getDeclaredFields();
        Map<String, String> headerNames = new LinkedHashMap<>();
        T instant = (T) tClass.getConstructors()[0].newInstance();
        for (Field field : fields) {
            field.setAccessible(true);
            if (field.getName().endsWith("_NAME")) {
                headerNames.put(field.getName().replace("_NAME", ""), String.valueOf(field.get(instant)));
            }
        }
        return headerNames;
    }

    public <T> Map<String, TypeOfValue> getValue(Class<T> tClass, T item) throws IllegalAccessException {
        Field[] fields = tClass.getDeclaredFields();
        Map<String, TypeOfValue> values = new HashMap<>();
        for (Field field : fields) {
            field.setAccessible(true);
            if (!field.getName().endsWith("_NAME")) {
                Object data = field.get(item);
                String name = field.getName();
                String value = null;
                if (data != null) {
                    Type typeOfValue = field.getType();
                    if (field.isEnumConstant()) {
                        value = (Enum.valueOf((Class) typeOfValue, String.valueOf(data))).toString();
                    } else if (typeOfValue.getTypeName().equalsIgnoreCase(BigDecimal.class.getTypeName())) {
                        value = String.valueOf(((BigDecimal) data).doubleValue());
                    } else if (typeOfValue.getTypeName().equalsIgnoreCase(Instant.class.getTypeName())) {
                        LocalDateTime localDateTime = LocalDateTime.ofInstant(Instant.parse(String.valueOf(data)), ZoneId.systemDefault());
                        value = localDateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
                    } else {
                        value = String.valueOf(data);
                    }
                }
                values.put(name, new TypeOfValue(field.getType().getTypeName(), value, field.isEnumConstant()));
            }
        }
        return values;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class TypeOfValue {
        String typeName;
        String value;
        @Builder.Default
        Boolean isEnum = false;
    }
}
