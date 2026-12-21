package br.com.yourmenu.customer.entrypoint.controller.dto.requests;

import br.com.yourmenu.customer.entrypoint.controller.validation.ValidPhoneNumber;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

public record PatchCustomerRequestDTO(@Schema(example = "Jessica") String firstName,
                                      @Schema(example = "Alauk") String lastName,
                                      @Schema(example = "+5511999990000")  @ValidPhoneNumber String phone,
                                      @Schema(example = "1991-06-04") LocalDate dateOfBirth){
}
