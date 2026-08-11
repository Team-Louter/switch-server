package kr.it.louter.domain.profile.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import kr.it.louter.domain.profile.entity.UnlockConditions;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Converter
public class UnlockConditionsConverter implements AttributeConverter<List<UnlockConditions>, String> {

    private static final String DELIMITER = ",";

    @Override
    public String convertToDatabaseColumn(List<UnlockConditions> attribute) {
        if (attribute == null || attribute.isEmpty()) {
            return "";
        }
        return attribute.stream()
                .map(Enum::name)
                .collect(Collectors.joining(DELIMITER));
    }
    
    @Override
    public List<UnlockConditions> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.stream(dbData.split(DELIMITER))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(UnlockConditions::valueOf)
                .collect(Collectors.toList());
    }
}