package com.desafio.cnab.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ImportResultDTO {
    private int totalLines;
    private int importedCount;
    private int errorCount;
    private String message;
}
