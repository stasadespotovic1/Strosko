package si.um.feri.backend.vao;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.YearMonth;

@Converter
public class YearMonthConverter implements AttributeConverter<YearMonth, String> {

    @Override
    public String convertToDatabaseColumn(YearMonth mesec) {
        return mesec == null ? null : mesec.toString();
    }

    @Override
    public YearMonth convertToEntityAttribute(String vrednost) {
        return vrednost == null ? null : YearMonth.parse(vrednost);
    }
}