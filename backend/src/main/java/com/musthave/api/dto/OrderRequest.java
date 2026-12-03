package com.musthave.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record OrderRequest(
        @NotEmpty(message = "O pedido precisa de pelo menos uma roupa")
        List<@Valid Item> items
) {
    public record Item(
            @NotNull(message = "Informe a roupa") Long clothingId,
            @NotNull(message = "Informe a quantidade") @Positive(message = "A quantidade deve ser maior que zero") Integer quantity
    ) {}
}
