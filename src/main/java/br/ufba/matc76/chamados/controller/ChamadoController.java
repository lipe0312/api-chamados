package br.ufba.matc76.chamados.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

import br.ufba.matc76.chamados.dto.ChamadoEntradaDTO;
import br.ufba.matc76.chamados.dto.ChamadoSaidaDTO;
import br.ufba.matc76.chamados.dto.Resumo;
import br.ufba.matc76.chamados.model.Chamado;
import br.ufba.matc76.chamados.model.Prioridade;
import br.ufba.matc76.chamados.model.Status;
import br.ufba.matc76.chamados.repository.ChamadoRepository;

@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    private final ChamadoRepository repository;

    public ChamadoController(ChamadoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<ChamadoSaidaDTO> listar() {
        return paraDTO(repository.findAll(Sort.by("id")));
    }

    @GetMapping("/{id}")
    public ChamadoSaidaDTO buscarPorId(@PathVariable Long id) {
        return ChamadoSaidaDTO.de(buscarOu404(id));
    }

    @GetMapping("/setor")
    public List<ChamadoSaidaDTO> buscarPorSetor(@RequestParam String nome) {
        return paraDTO(repository.findBySetorIgnoreCase(nome));
    }

    @GetMapping("/prioridade")
    public List<ChamadoSaidaDTO> buscarPorPrioridade(@RequestParam String nivel) {
        try {
            return paraDTO(repository.findByPrioridade(Prioridade.valueOf(nivel.toUpperCase())));
        } catch (IllegalArgumentException e) {
            return List.of(); // nível inexistente: lista vazia, como no Trabalho 01
        }
    }

    @GetMapping("/busca")
    public List<ChamadoSaidaDTO> buscarPorTitulo(@RequestParam String texto) {
        return paraDTO(repository.findByTituloContainingIgnoreCase(texto));
    }

    @GetMapping("/criticos")
    public List<ChamadoSaidaDTO> listarCriticos() {
        return paraDTO(repository.findByPrioridadeAndStatusNot(Prioridade.ALTA, Status.RESOLVIDO));
    }

    @GetMapping("/resumo")
    public Resumo resumo() {
        return new Resumo(
            repository.countByStatus(Status.ABERTO),
            repository.countByStatus(Status.EM_ANDAMENTO),
            repository.countByStatus(Status.RESOLVIDO),
            repository.count()
        );
    }

    @PostMapping
    public ResponseEntity<ChamadoSaidaDTO> cadastrar(@Valid @RequestBody ChamadoEntradaDTO dto) {
        // Um novo chamado começa ABERTO se o status não for informado
        Status status = dto.status() != null ? dto.status() : Status.ABERTO;
        Chamado salvo = repository.save(
            new Chamado(dto.titulo(), dto.solicitante(), dto.setor(), dto.prioridade(), status));
        return ResponseEntity.created(URI.create("/chamados/" + salvo.getId()))
            .body(ChamadoSaidaDTO.de(salvo));
    }

    @PutMapping("/{id}")
    public ChamadoSaidaDTO atualizar(@PathVariable Long id, @Valid @RequestBody ChamadoEntradaDTO dto) {
        Chamado chamado = buscarOu404(id);
        chamado.setTitulo(dto.titulo());
        chamado.setSolicitante(dto.solicitante());
        chamado.setSetor(dto.setor());
        chamado.setPrioridade(dto.prioridade());
        if (dto.status() != null) {
            chamado.setStatus(dto.status());
        }
        return ChamadoSaidaDTO.de(repository.save(chamado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        repository.delete(buscarOu404(id));
        return ResponseEntity.noContent().build();
    }

    private Chamado buscarOu404(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chamado não encontrado"));
    }

    private List<ChamadoSaidaDTO> paraDTO(List<Chamado> chamados) {
        return chamados.stream().map(ChamadoSaidaDTO::de).toList();
    }

    // Devolve o motivo do erro no corpo da resposta (ex.: 404 de chamado inexistente)
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> tratarErro(ResponseStatusException erro) {
        return ResponseEntity.status(erro.getStatusCode())
            .body(Map.of(
                "status", erro.getStatusCode().value(),
                "erro", erro.getReason()
            ));
    }
}
