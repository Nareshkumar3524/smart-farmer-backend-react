package com.smartfarmer.assistance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpertResponseRequest {

    @NotBlank(message = "Solution text is required")
    @Size(max = 10000)
    private String solutionText;
}
