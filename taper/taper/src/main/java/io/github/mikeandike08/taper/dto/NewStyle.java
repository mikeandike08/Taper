package io.github.mikeandike08.taper.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NewStyle (@NotBlank(message="Name is required") @Size(max = 1000) String name){}
