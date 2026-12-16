package io.github.mikeandike08.taper.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record StyleResponse(@Schema(description="The saved name of the style") String savedName) {}
