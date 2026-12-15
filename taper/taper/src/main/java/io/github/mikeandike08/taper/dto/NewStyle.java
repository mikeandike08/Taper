package io.github.mikeandike08.taper.dto;

import jakarta.validation.constraints.NotBlank;

public record NewStyle (@NotBlank(message="Name is required") String name){}
