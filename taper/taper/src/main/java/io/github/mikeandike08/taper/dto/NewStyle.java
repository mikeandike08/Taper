package io.github.mikeandike08.taper.dto;

import io.github.mikeandike08.taper.constants.StyleConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NewStyle (@NotBlank(message="Name is required") @Size(max = StyleConstants.STYLE_MAX_CHARACTER_LENGTH, min = 1) String name){}
