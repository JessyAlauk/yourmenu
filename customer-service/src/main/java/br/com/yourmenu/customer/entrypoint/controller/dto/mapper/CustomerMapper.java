package br.com.yourmenu.customer.entrypoint.controller.dto.mapper;

import br.com.yourmenu.customer.core.domain.CustomerDomain;
import br.com.yourmenu.customer.entrypoint.controller.dto.requests.PostCustomerRequestDTO;
import br.com.yourmenu.customer.entrypoint.controller.dto.requests.PatchCustomerRequestDTO;
import br.com.yourmenu.customer.entrypoint.controller.dto.responses.GetCustomerResponseDTO;

import java.util.UUID;

public final class CustomerMapper {

    private CustomerMapper() {
    }

    public static CustomerDomain toSave(PostCustomerRequestDTO postCustomerRequestDTO){
        return new CustomerDomain(null,
                postCustomerRequestDTO.firstName(),
                postCustomerRequestDTO.lastName(),
                postCustomerRequestDTO.phone(),
                postCustomerRequestDTO.dateOfBirth());
    }

    public static CustomerDomain toSave(PatchCustomerRequestDTO patchCustomerRequestDTO, UUID id){
        return new CustomerDomain(id,
                patchCustomerRequestDTO.firstName(),
                patchCustomerRequestDTO.lastName(),
                patchCustomerRequestDTO.phone(),
                patchCustomerRequestDTO.dateOfBirth());
    }

    public static GetCustomerResponseDTO toResponse(CustomerDomain customerDomain){
        return new GetCustomerResponseDTO(customerDomain.customerId(),
                customerDomain.firstName(),
                customerDomain.lastName(),
                customerDomain.phone(),
                customerDomain.dateOfBirth());
    }

}
