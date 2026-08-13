package com.example.demo.api;

import com.example.demo.api.dto.CreateCustomerRequest;
import com.example.demo.api.dto.CustomerResponse;
import com.example.demo.application.ports.in.CreateCustomerUseCase;
import com.example.demo.application.ports.in.GetCustomerUseCase;
import com.example.demo.application.ports.in.SearchCustomersUseCase;
import com.example.demo.domain.model.CustomerSearchFilter;
import com.example.demo.domain.model.TipoPessoa;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/clientes")
@Tag(name = "Clientes", description = "Cadastro e consulta de clientes")
public class CustomerController {

    private final CreateCustomerUseCase createCustomerUseCase;
    private final GetCustomerUseCase getCustomerUseCase;
    private final SearchCustomersUseCase searchCustomersUseCase;

    public CustomerController(CreateCustomerUseCase createCustomerUseCase,
                             GetCustomerUseCase getCustomerUseCase,
                             SearchCustomersUseCase searchCustomersUseCase) {
        this.createCustomerUseCase = createCustomerUseCase;
        this.getCustomerUseCase = getCustomerUseCase;
        this.searchCustomersUseCase = searchCustomersUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar cliente", description = "Cria um novo cliente pessoa física ou jurídica")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cliente criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Documento ou dados de cliente inválidos"),
            @ApiResponse(responseCode = "409", description = "Documento já cadastrado")
    })
    public CustomerResponse create(@RequestBody CreateCustomerRequest request) {
        return CustomerResponse.from(createCustomerUseCase.execute(request.toCommand()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar cliente por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cliente encontrado"),
            @ApiResponse(responseCode = "404", description = "Cliente não encontrado")
    })
    public CustomerResponse getById(@Parameter(description = "Identificador do cliente") @PathVariable UUID id) {
        return CustomerResponse.from(getCustomerUseCase.execute(id));
    }

    @GetMapping
    @Operation(summary = "Pesquisar clientes", description = "Pesquisa clientes filtrando por documento e/ou tipo de pessoa")
    public List<CustomerResponse> search(@Parameter(description = "Documento (CPF/CNPJ) para filtro") @RequestParam(required = false) String documento,
                                        @Parameter(description = "Tipo de pessoa para filtro") @RequestParam(required = false) TipoPessoa tipoPessoa) {
        return searchCustomersUseCase.execute(new CustomerSearchFilter(documento, tipoPessoa)).stream()
                .map(CustomerResponse::from)
                .toList();
    }
}
