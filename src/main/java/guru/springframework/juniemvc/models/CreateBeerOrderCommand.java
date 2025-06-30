package guru.springframework.juniemvc.models;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * Command object for creating a new beer order
 */
public record CreateBeerOrderCommand(
        @NotBlank(message = "Customer reference is required")
        String customerRef,
        
        @NotEmpty(message = "Order must contain at least one line item")
        @Valid
        List<CreateBeerOrderLineCommand> orderLines
) {
}