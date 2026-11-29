package com.example.common.dto;

import com.example.common.validation.ValidModVersion;
import lombok.Data;

@Data
public class ModificationDto {
    private Long id;
    private Long gameId;
    private String name;
    private String description;
    @ValidModVersion
    private String version;
    private String authorUsername;
}