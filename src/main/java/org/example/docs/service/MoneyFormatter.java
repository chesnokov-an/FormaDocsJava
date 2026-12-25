package org.example.docs.service;

import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

@UtilityClass
public class MoneyFormatter {

    public String format(BigDecimal value) {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.forLanguageTag("ru"));
        DecimalFormat format = new DecimalFormat("#,##0.00", symbols);
        return format.format(value).replace('\u00A0', ' ');
    }
}
