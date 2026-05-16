package com.faure.mockcatalog;

import java.math.BigDecimal;

public record ProductDto(int id, String label, String type, boolean imported, BigDecimal netPrice) {
}
