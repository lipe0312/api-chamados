package br.ufba.matc76.chamados.controller;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import br.ufba.matc76.chamados.model.Chamado;
import br.ufba.matc76.chamados.model.Prioridade;
import br.ufba.matc76.chamados.model.Resumo;
import br.ufba.matc76.chamados.model.Status;

@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    // Gerador de IDs únicos para os chamados
    private final AtomicLong proximoId = new AtomicLong(1);

    // Armazenamento em memória (perdido ao reiniciar a aplicação)
    private final List<Chamado> chamados = new CopyOnWriteArrayList<>(
        List.of(
            novo("Impressora não imprime", "Ana Souza", "Financeiro", Prioridade.MEDIA, Status.ABERTO),
            novo("Computador não liga", "Bruno Lima", "RH", Prioridade.ALTA, Status.EM_ANDAMENTO),
            novo("Sem acesso à rede Wi-Fi", "Carla Mendes", "Comercial", Prioridade.ALTA, Status.ABERTO),
            novo("Reset de senha do e-mail", "Diego Rocha", "Financeiro", Prioridade.BAIXA, Status.RESOLVIDO),
            novo("Impressora com papel atolado", "Elaine Costa", "Jurídico", Prioridade.BAIXA, Status.ABERTO),
            novo("Servidor de arquivos lento", "Fábio Santos", "TI", Prioridade.ALTA, Status.RESOLVIDO),
            novo("Instalação do pacote Office", "Gabriela Alves", "Marketing", Prioridade.MEDIA, Status.EM_ANDAMENTO),
            novo("Conta de acesso bloqueada", "Henrique Dias", "RH", Prioridade.ALTA, Status.ABERTO),
            novo("Monitor piscando", "Isabela Martins", "Comercial", Prioridade.MEDIA, Status.RESOLVIDO),
            novo("Cabo de rede danificado", "João Pereira", "Financeiro", Prioridade.MEDIA, Status.EM_ANDAMENTO),
            novo("Teclado com teclas falhando", "Karina Ribeiro", "Marketing", Prioridade.BAIXA, Status.EM_ANDAMENTO),
            novo("VPN não conecta", "Lucas Ferreira", "TI", Prioridade.ALTA, Status.EM_ANDAMENTO)
        )
    );

    private Chamado novo(String titulo, String solicitante, String setor,
                         Prioridade prioridade, Status status) {
        return new Chamado(proximoId.getAndIncrement(), titulo, solicitante, setor, prioridade, status);
    }

    @GetMapping
    public List<Chamado> listar() {
        return chamados;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Chamado> buscarPorId(@PathVariable Long id) {
        return chamados.stream()
            .filter(chamado -> chamado.id().equals(id))
            .findFirst()
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/setor")
    public List<Chamado> buscarPorSetor(@RequestParam String nome) {
        return chamados.stream()
            .filter(chamado -> chamado.setor().equalsIgnoreCase(nome))
            .toList();
    }

    @GetMapping("/prioridade")
    public List<Chamado> buscarPorPrioridade(@RequestParam String nivel) {
        return chamados.stream()
            .filter(chamado -> chamado.prioridade().name().equalsIgnoreCase(nivel))
            .toList();
    }

    @GetMapping("/busca")
    public List<Chamado> buscarPorTitulo(@RequestParam String texto) {
        return chamados.stream()
            .filter(chamado ->
                chamado.titulo()
                    .toLowerCase()
                    .contains(texto.toLowerCase())
            )
            .toList();
    }

    @GetMapping("/criticos")
    public List<Chamado> listarCriticos() {
        return chamados.stream()
            .filter(chamado -> chamado.prioridade() == Prioridade.ALTA
                && chamado.status() != Status.RESOLVIDO)
            .toList();
    }

    @GetMapping("/resumo")
    public Resumo resumo() {
        return new Resumo(
            contarPorStatus(Status.ABERTO),
            contarPorStatus(Status.EM_ANDAMENTO),
            contarPorStatus(Status.RESOLVIDO),
            chamados.size()
        );
    }

    private long contarPorStatus(Status status) {
        return chamados.stream()
            .filter(chamado -> chamado.status() == status)
            .count();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Chamado cadastrar(@RequestBody Chamado dados) {
        if (vazio(dados.titulo()) || vazio(dados.solicitante())
                || vazio(dados.setor()) || dados.prioridade() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Campos obrigatórios: titulo, solicitante, setor e prioridade");
        }

        // O ID é sempre gerado pela API; um novo chamado começa ABERTO se o status não for informado
        Chamado chamado = novo(
            dados.titulo(),
            dados.solicitante(),
            dados.setor(),
            dados.prioridade(),
            dados.status() != null ? dados.status() : Status.ABERTO
        );

        chamados.add(chamado);

        return chamado;
    }

    private boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }

    // Devolve o motivo do erro no corpo da resposta (ex.: 400 no cadastro inválido)
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> tratarErro(ResponseStatusException erro) {
        return ResponseEntity.status(erro.getStatusCode())
            .body(Map.of(
                "status", erro.getStatusCode().value(),
                "erro", erro.getReason()
            ));
    }
}
