package az.ingress.userms.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordDto(@NotBlank @Size(min = 8) String newPassword,
                               @NotBlank String repeatPassword) {
}
