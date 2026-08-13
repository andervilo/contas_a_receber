package com.example.demo.api;

import com.example.demo.api.dto.CreateReceivableRequest;
import com.example.demo.api.dto.ReceivableResponse;
import com.example.demo.application.ports.in.CancelReceivableUseCase;
import com.example.demo.application.ports.in.CreateReceivableUseCase;
import com.example.demo.application.ports.in.GetReceivableUseCase;
import com.example.demo.application.ports.in.SearchReceivablesUseCase;
import com.example.demo.domain.model.ReceivableSearchFilter;
import com.example.demo.domain.model.SituacaoTitulo;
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

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/titulos")
@Tag(name = "Títulos", description = "Criação, consulta e cancelamento de títulos a receber")
public class ReceivableController {

    private final CreateReceivableUseCase createReceivableUseCase;
    private final GetReceivableUseCase getReceivableUseCase;
    private final SearchReceivablesUseCase searchReceivablesUseCase;
    private final CancelReceivableUseCase cancelReceivableUseCase;

    public ReceivableController(CreateReceivableUseCase createReceivableUseCase,
                                GetReceivableUseCase getReceivableUseCase,
                                SearchReceivablesUseCase searchReceivablesUseCase,
                                CancelReceivableUseCase cancelReceivableUseCase) {
        this.createReceivableUseCase = createReceivableUseCase;
        this.getReceivableUseCase = getReceivableUseCase;
        this.searchReceivablesUseCase = searchReceivablesUseCase;
        this.cancelReceivableUseCase = cancelReceivableUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar título a receber", description = "Cria um título com uma ou mais parcelas para um cliente ativo")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Título criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados do título inválidos ou cliente inativo"),
            @ApiResponse(responseCode = "404", description = "Cliente não encontrado")
    })
    public ReceivableResponse create(@RequestBody CreateReceivableRequest request) {
        return ReceivableResponse.from(createReceivableUseCase.execute(request.toCommand()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar título por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Título encontrado"),
            @ApiResponse(responseCode = "404", description = "Título não encontrado")
    })
    public ReceivableResponse getById(@Parameter(description = "Identificador do título") @PathVariable UUID id) {
        return ReceivableResponse.from(getReceivableUseCase.execute(id));
    }

    @GetMapping
    @Operation(summary = "Pesquisar títulos", description = "Pesquisa títulos filtrando por cliente, situação e período de vencimento")
    public List<ReceivableResponse> search(@Parameter(description = "Identificador do cliente") @RequestParam(required = false) UUID clienteId,
                                          @Parameter(description = "Situação do título") @RequestParam(required = false) SituacaoTitulo situacao,
                                          @Parameter(description = "Data inicial de vencimento") @RequestParam(required = false) LocalDate vencimentoInicio,
                                          @Parameter(description = "Data final de vencimento") @RequestParam(required = false) LocalDate vencimentoFim) {
        return searchReceivablesUseCase.execute(new ReceivableSearchFilter(clienteId, situacao, vencimentoInicio, vencimentoFim))
                .stream()
                .map(ReceivableResponse::from)
                .toList();
    }

    @PostMapping("/{id}/cancelamento")
    @Operation(summary = "Cancelar título", description = "Cancela um título que ainda não possui recebimentos")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Título cancelado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Título não encontrado"),
            @ApiResponse(responseCode = "409", description = "Título não pode ser cancelado")
    })
    public ReceivableResponse cancel(@Parameter(description = "Identificador do título") @PathVariable UUID id) {
        return ReceivableResponse.from(cancelReceivableUseCase.execute(id));
    }
}
