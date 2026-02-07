package com.smartfarmer.assistance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpertResponseDto {

    private Long id;
    private String solutionText;
    private Long expertId;
    private String expertName;
    private LocalDateTime respondedAt;
}
