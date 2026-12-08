# API REST — Gerenciamento de Chamados de Suporte Técnico

Trabalho 02 da disciplina **Linguagens para Aplicação Comercial** (UFBA, 2026.2) — Prof. Joselito Júnior.

**Integrante:**
- Filipe Santana

API REST em **Java + Spring Boot** para registrar, consultar e acompanhar chamados de suporte técnico. No Trabalho 02 a API passou a gravar os chamados no **PostgreSQL** com **Spring Data JPA**, ganhou as operações de **atualização e exclusão** e passou a usar **DTOs** nas requisições e respostas.

> A versão do Trabalho 01 (dados em memória) está marcada com a tag [`trabalho-01`](../../tree/trabalho-01) e a do Trabalho 02 com a tag [`trabalho-02`](../../tree/trabalho-02). As alterações entre as duas podem ser vistas em [`trabalho-01...trabalho-02`](../../compare/trabalho-01...trabalho-02).

---

## Tecnologias

- Java 21+ (testado com Java 23)
- Spring Boot 4.1.1 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- PostgreSQL 16 (driver `org.postgresql:postgresql`)
- Hibernate (implementação JPA usada pelo Spring Data JPA)
- Maven (via Maven Wrapper `mvnw`)
- Docker (opcional, para subir o banco)

## Como configurar e executar

### 1. Banco de dados

Com Docker, basta subir o PostgreSQL definido no [`docker-compose.yml`](docker-compose.yml):

```bash
docker compose up -d
```

Isso cria o banco `chamados` (usuário `chamados`, senha `chamados`) na porta `5432`, com os dados guardados no volume `dados`.

Sem Docker, use um PostgreSQL instalado e crie o usuário e o banco:

```sql
CREATE USER chamados WITH PASSWORD 'chamados';
CREATE DATABASE chamados OWNER chamados;
```

A tabela **não** precisa ser criada à mão: o Hibernate cria/atualiza a tabela `chamados` a partir da entidade (`spring.jpa.hibernate.ddl-auto=update`).

### 2. Aplicação

```bash
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`. Na primeira execução, a classe `DadosIniciais` cadastra **12 chamados fictícios**; nas execuções seguintes ela não cadastra de novo, porque o banco já tem dados.

A conexão está em [`application.properties`](src/main/resources/application.properties) e pode ser trocada por variáveis de ambiente, sem mexer no código:

| Variável                     | Padrão                                         |
|------------------------------|------------------------------------------------|
| `SPRING_DATASOURCE_URL`      | `jdbc:postgresql://localhost:5432/chamados`    |
| `SPRING_DATASOURCE_USERNAME` | `chamados`                                     |
| `SPRING_DATASOURCE_PASSWORD` | `chamados`                                     |
| `PORT`                       | `8080`                                         |

Exemplo (banco em outra porta e API na 8081):

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5440/chamados PORT=8081 ./mvnw spring-boot:run
```

Para reproduzir os testes de demonstração (com a API rodando):

```bash
./testes.sh          # porta 8080
./testes.sh 8081     # outra porta
```

## Estrutura do projeto

```
src/main/java/br/ufba/matc76/chamados/
├── ChamadosApplication.java          # classe principal (@SpringBootApplication)
├── config/
│   └── DadosIniciais.java            # cadastra os 12 chamados iniciais (só se o banco estiver vazio)
├── controller/
│   └── ChamadoController.java        # endpoints REST, usa o repository e os DTOs
├── dto/
│   ├── ChamadoEntradaDTO.java        # JSON recebido no POST e no PUT
│   ├── ChamadoSaidaDTO.java          # JSON devolvido pela API
│   └── Resumo.java                   # JSON devolvido pelo /resumo
├── model/
│   ├── Chamado.java                  # entidade JPA (tabela chamados)
│   ├── Prioridade.java               # enum BAIXA, MEDIA, ALTA
│   └── Status.java                   # enum ABERTO, EM_ANDAMENTO, RESOLVIDO
└── repository/
    └── ChamadoRepository.java        # interface Spring Data JPA
```

## Modelo

| Campo         | Tipo         | Coluna no banco                              |
|---------------|--------------|----------------------------------------------|
| `id`          | `Long`       | `bigint`, chave primária gerada pelo banco   |
| `titulo`      | `String`     | `varchar(120)`, obrigatório                  |
| `solicitante` | `String`     | `varchar(80)`, obrigatório                   |
| `setor`       | `String`     | `varchar(60)`, obrigatório                   |
| `prioridade`  | `Prioridade` | `varchar(20)` com o nome do enum (`ALTA`...) |
| `status`      | `Status`     | `varchar(20)` com o nome do enum (`ABERTO`...)|

## Endpoints

| Método | Rota                                 | Descrição                                            | Sucesso | Não encontrado |
|--------|--------------------------------------|------------------------------------------------------|---------|----------------|
| GET    | `/chamados`                          | Lista todos os chamados                              | 200     | —              |
| GET    | `/chamados/{id}`                     | Consulta um chamado pelo ID                          | 200     | 404            |
| GET    | `/chamados/setor?nome=financeiro`    | Filtra por setor (ignora maiúsculas/minúsculas)      | 200     | 200 + `[]`     |
| GET    | `/chamados/prioridade?nivel=alta`    | Filtra por prioridade (ignora maiúsculas/minúsculas) | 200     | 200 + `[]`     |
| GET    | `/chamados/busca?texto=impressora`   | Busca por trecho do título                           | 200     | 200 + `[]`     |
| GET    | `/chamados/criticos`                 | Prioridade `ALTA` **e** status diferente de `RESOLVIDO` | 200  | —              |
| GET    | `/chamados/resumo`                   | Quantidade de chamados por status e total            | 200     | —              |
| POST   | `/chamados`                          | Cadastra um chamado                                  | 201     | —              |
| PUT    | `/chamados/{id}`                     | Atualiza os dados de um chamado (**novo**)           | 200     | 404            |
| DELETE | `/chamados/{id}`                     | Exclui um chamado (**novo**)                         | 204     | 404            |

**Corpo do POST e do PUT (`ChamadoEntradaDTO`):**

```json
{
  "titulo": "Impressora sem toner",
  "solicitante": "Marina Oliveira",
  "setor": "Financeiro",
  "prioridade": "ALTA",
  "status": "ABERTO"
}
```

- `titulo`, `solicitante`, `setor` e `prioridade` são obrigatórios (senão a API retorna **400 Bad Request**).
- `status` é opcional: no POST o chamado começa `ABERTO`; no PUT o status atual é mantido.
- O DTO de entrada não tem `id`: o identificador é sempre gerado pelo banco.

**Resposta (`ChamadoSaidaDTO`)** — mesmo formato JSON do Trabalho 01:

```json
{"id":13,"titulo":"Impressora sem toner","solicitante":"Marina Oliveira","setor":"Financeiro","prioridade":"ALTA","status":"ABERTO"}
```

---

## Testes e demonstração

As requisições foram executadas com `curl` pelo script [`testes.sh`](testes.sh), com o banco recém-criado. A saída completa (com cabeçalhos) está em [`evidencias.txt`](evidencias.txt). Na execução registrada a API rodou na porta 8081.

### 1. Listar todos os chamados

```bash
curl -i http://localhost:8080/chamados
```

```
HTTP/1.1 200
[{"id":1,"titulo":"Impressora não imprime","solicitante":"Ana Souza","setor":"Financeiro","prioridade":"MEDIA","status":"ABERTO"},
 {"id":2,"titulo":"Computador não liga","solicitante":"Bruno Lima","setor":"RH","prioridade":"ALTA","status":"EM_ANDAMENTO"},
 ... (12 chamados no total) ...
 {"id":12,"titulo":"VPN não conecta","solicitante":"Lucas Ferreira","setor":"TI","prioridade":"ALTA","status":"EM_ANDAMENTO"}]
```

**Explicação:** `repository.findAll(Sort.by("id"))` faz um `SELECT` na tabela `chamados` ordenado pelo ID; cada entidade é convertida em `ChamadoSaidaDTO` antes de virar JSON.

### 2. Consultar chamado por ID

```bash
curl -i http://localhost:8080/chamados/3
```

```
HTTP/1.1 200
{"id":3,"titulo":"Sem acesso à rede Wi-Fi","solicitante":"Carla Mendes","setor":"Comercial","prioridade":"ALTA","status":"ABERTO"}
```

**Explicação:** `findById(3)` encontra o registro no banco e a API devolve o DTO com status 200.

### 3. Consultar ID inexistente

```bash
curl -i http://localhost:8080/chamados/999
```

```
HTTP/1.1 404
{"status":404,"erro":"Chamado não encontrado"}
```

**Explicação:** `findById` devolve um `Optional` vazio; o método `buscarOu404` lança `ResponseStatusException(NOT_FOUND)` e a API responde 404.

### 4. Filtrar por setor

```bash
curl -i "http://localhost:8080/chamados/setor?nome=FINANCEIRO"
```

```
HTTP/1.1 200
[{"id":1,"titulo":"Impressora não imprime",...,"setor":"Financeiro",...},
 {"id":4,"titulo":"Reset de senha do e-mail",...,"setor":"Financeiro",...},
 {"id":10,"titulo":"Cabo de rede danificado",...,"setor":"Financeiro",...}]
```

**Explicação:** o método `findBySetorIgnoreCase` do repository gera a consulta comparando sem diferenciar maiúsculas/minúsculas, por isso `FINANCEIRO` encontra "Financeiro".

### 5. Filtrar por prioridade

```bash
curl -i "http://localhost:8080/chamados/prioridade?nivel=alta"
```

```
HTTP/1.1 200
[{"id":2,...,"prioridade":"ALTA","status":"EM_ANDAMENTO"},
 {"id":3,...,"prioridade":"ALTA","status":"ABERTO"},
 {"id":6,...,"prioridade":"ALTA","status":"RESOLVIDO"},
 {"id":8,...,"prioridade":"ALTA","status":"ABERTO"},
 {"id":12,...,"prioridade":"ALTA","status":"EM_ANDAMENTO"}]
```

**Explicação:** o texto `alta` é convertido para o enum `Prioridade.ALTA` e consultado com `findByPrioridade`. Um nível que não existe (ex.: `urgente`) retorna lista vazia, como no Trabalho 01.

### 6. Buscar pelo título

```bash
curl -i "http://localhost:8080/chamados/busca?texto=impressora"
```

```
HTTP/1.1 200
[{"id":1,"titulo":"Impressora não imprime",...},
 {"id":5,"titulo":"Impressora com papel atolado",...}]
```

**Explicação:** `findByTituloContainingIgnoreCase` vira um `LIKE '%impressora%'` sem diferenciar maiúsculas/minúsculas.

### 7. Listar chamados críticos

```bash
curl -i http://localhost:8080/chamados/criticos
```

```
HTTP/1.1 200
[{"id":2,"titulo":"Computador não liga",...,"prioridade":"ALTA","status":"EM_ANDAMENTO"},
 {"id":3,"titulo":"Sem acesso à rede Wi-Fi",...,"prioridade":"ALTA","status":"ABERTO"},
 {"id":8,"titulo":"Conta de acesso bloqueada",...,"prioridade":"ALTA","status":"ABERTO"},
 {"id":12,"titulo":"VPN não conecta",...,"prioridade":"ALTA","status":"EM_ANDAMENTO"}]
```

**Explicação:** `findByPrioridadeAndStatusNot(ALTA, RESOLVIDO)` aplica os dois critérios no banco. O chamado 6 é de prioridade alta, mas fica de fora por estar resolvido.

### 8. Resumo por status

```bash
curl -i http://localhost:8080/chamados/resumo
```

```
HTTP/1.1 200
{"abertos":4,"emAndamento":5,"resolvidos":3,"total":12}
```

**Explicação:** cada quantidade vem de `countByStatus(...)` e o total de `count()`, ou seja, de consultas `SELECT COUNT(*)` no banco.

### 9. Cadastrar novo chamado

```bash
curl -i -X POST http://localhost:8080/chamados \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Impressora sem toner","solicitante":"Marina Oliveira","setor":"Financeiro","prioridade":"ALTA"}'
```

```
HTTP/1.1 201
Location: /chamados/13
{"id":13,"titulo":"Impressora sem toner","solicitante":"Marina Oliveira","setor":"Financeiro","prioridade":"ALTA","status":"ABERTO"}
```

**Explicação:** o JSON é recebido como `ChamadoEntradaDTO`, convertido em entidade `Chamado` e gravado com `save()` (um `INSERT`). O banco gerou o ID 13, o status ficou `ABERTO` por não ter sido informado, e a API respondeu 201 com o DTO de saída.

### 10. Cadastro inválido (sem título)

```bash
curl -i -X POST http://localhost:8080/chamados \
  -H "Content-Type: application/json" \
  -d '{"solicitante":"Marina Oliveira","setor":"Financeiro","prioridade":"BAIXA"}'
```

```
HTTP/1.1 400
{"timestamp":"...","status":400,"error":"Bad Request","path":"/chamados"}
```

**Explicação:** o `@Valid` verifica as anotações do DTO (`@NotBlank` no título) antes de chamar o método; como o título está ausente, nada é gravado e a API retorna 400.

### 11. Atualizar um chamado

```bash
curl -i -X PUT http://localhost:8080/chamados/13 \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Impressora sem toner no 2º andar","solicitante":"Marina Oliveira","setor":"Financeiro","prioridade":"MEDIA","status":"EM_ANDAMENTO"}'
```

```
HTTP/1.1 200
{"id":13,"titulo":"Impressora sem toner no 2º andar","solicitante":"Marina Oliveira","setor":"Financeiro","prioridade":"MEDIA","status":"EM_ANDAMENTO"}
```

**Explicação:** o chamado 13 é buscado com `findById`, seus campos são alterados com os setters e `save()` faz um `UPDATE` no mesmo registro. O ID continua 13: nenhum chamado novo foi criado.

### 12. Consultar o chamado após a atualização

```bash
curl -i http://localhost:8080/chamados/13
```

```
HTTP/1.1 200
{"id":13,"titulo":"Impressora sem toner no 2º andar",...,"prioridade":"MEDIA","status":"EM_ANDAMENTO"}
```

**Explicação:** a consulta confirma que a alteração foi gravada no banco.

### 13. Atualizar ID inexistente

```bash
curl -i -X PUT http://localhost:8080/chamados/999 \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Teste","solicitante":"Teste","setor":"TI","prioridade":"BAIXA"}'
```

```
HTTP/1.1 404
{"status":404,"erro":"Chamado não encontrado"}
```

**Explicação:** o PUT usa o mesmo `buscarOu404`; como o ID não existe, a API responde 404 e não cria um chamado novo por acidente.

### 14. Excluir um chamado

```bash
curl -i -X DELETE http://localhost:8080/chamados/5
```

```
HTTP/1.1 204
```

**Explicação:** o chamado 5 é buscado e removido com `repository.delete(...)` (um `DELETE` no banco). A resposta 204 indica sucesso sem corpo.

### 15. Consultar o chamado excluído

```bash
curl -i http://localhost:8080/chamados/5
```

```
HTTP/1.1 404
{"status":404,"erro":"Chamado não encontrado"}
```

**Explicação:** o registro não existe mais no banco, então a consulta retorna 404.

### 16. Excluir ID inexistente

```bash
curl -i -X DELETE http://localhost:8080/chamados/999
```

```
HTTP/1.1 404
{"status":404,"erro":"Chamado não encontrado"}
```

**Explicação:** não há o que excluir; a API responde 404.

### 17. Resumo após as alterações

```bash
curl -i http://localhost:8080/chamados/resumo
```

```
HTTP/1.1 200
{"abertos":3,"emAndamento":6,"resolvidos":3,"total":12}
```

**Explicação:** o cadastro somou 1 chamado, a exclusão do chamado 5 (que estava aberto) tirou 1, e a atualização moveu o chamado 13 de `ABERTO` para `EM_ANDAMENTO`. Total: 12.

### 18. Dados mantidos após reiniciar a aplicação

A aplicação foi encerrada (Ctrl+C) e iniciada de novo com `./mvnw spring-boot:run`. Em seguida:

```bash
curl -i http://localhost:8080/chamados/13
curl -i http://localhost:8080/chamados/5
curl -i http://localhost:8080/chamados/resumo
```

```
HTTP/1.1 200
{"id":13,"titulo":"Impressora sem toner no 2º andar","solicitante":"Marina Oliveira","setor":"Financeiro","prioridade":"MEDIA","status":"EM_ANDAMENTO"}

HTTP/1.1 404
{"erro":"Chamado não encontrado","status":404}

HTTP/1.1 200
{"abertos":3,"emAndamento":6,"resolvidos":3,"total":12}
```

**Explicação:** o chamado cadastrado e atualizado continua lá, o excluído continua excluído e o resumo é o mesmo de antes do reinício. Os dados estão no PostgreSQL, não na memória da aplicação. A carga inicial também não foi repetida, pois `DadosIniciais` só cadastra quando `count()` é zero.

---

## Análise técnica

### Alterações em relação ao Trabalho 01

- **`pom.xml`:** adicionadas as dependências `spring-boot-starter-data-jpa`, `spring-boot-starter-validation` e o driver `postgresql`.
- **`application.properties`:** configuração da conexão com o PostgreSQL e `ddl-auto=update`.
- **`Chamado`:** deixou de ser um `record` e virou uma **entidade JPA** (`@Entity`, `@Id`, `@GeneratedValue`, `@Enumerated`), com getters e setters.
- **`ChamadoRepository`** (novo): interface que estende `JpaRepository` e substitui a lista em memória.
- **`DadosIniciais`** (novo): cadastra os 12 chamados fictícios no banco, só se ele estiver vazio. Antes eles ficavam numa lista fixa dentro do controller.
- **DTOs** (novos): `ChamadoEntradaDTO` para o POST/PUT e `ChamadoSaidaDTO` para as respostas; `Resumo` foi movido para o pacote `dto`.
- **`ChamadoController`:** os filtros com `stream()` foram trocados por métodos do repository; o `AtomicLong` saiu (o ID agora é gerado pelo banco); foram criados o **PUT** e o **DELETE**; a validação manual do POST foi trocada por `@Valid` com anotações no DTO.
- O formato JSON das respostas e as rotas do Trabalho 01 foram mantidos.

### Como o Spring Data JPA e o Repository substituíram o armazenamento em memória

No Trabalho 01, os chamados ficavam numa `CopyOnWriteArrayList` dentro do controller, e cada filtro percorria essa lista com `stream().filter(...)`. Agora o controller recebe um `ChamadoRepository` pelo construtor:

```java
public interface ChamadoRepository extends JpaRepository<Chamado, Long> {
    List<Chamado> findBySetorIgnoreCase(String setor);
    List<Chamado> findByPrioridade(Prioridade prioridade);
    List<Chamado> findByTituloContainingIgnoreCase(String texto);
    List<Chamado> findByPrioridadeAndStatusNot(Prioridade prioridade, Status status);
    long countByStatus(Status status);
}
```

Não há implementação escrita: o Spring Data cria a classe em tempo de execução. Ao estender `JpaRepository<Chamado, Long>` (entidade e tipo do ID), ganhamos `findAll`, `findById`, `save`, `delete` e `count`. Os outros métodos são **consultas derivadas do nome**: o Spring lê `findBySetorIgnoreCase` e monta a consulta `WHERE upper(setor) = upper(?)`; `ContainingIgnoreCase` vira um `LIKE '%texto%'`; `AndStatusNot` vira `AND status <> ?`; `countByStatus` vira um `SELECT COUNT(*)`. Assim os filtros passaram a ser feitos pelo banco, e não mais em Java.

| Antes (Trabalho 01)                       | Agora (Trabalho 02)                                   |
|-------------------------------------------|-------------------------------------------------------|
| `chamados` (lista)                        | `repository.findAll(...)`                             |
| `stream().filter(id)`                     | `repository.findById(id)`                             |
| `filter(setor.equalsIgnoreCase)`          | `findBySetorIgnoreCase`                               |
| `filter(titulo.toLowerCase().contains)`   | `findByTituloContainingIgnoreCase`                    |
| `filter(ALTA && != RESOLVIDO)`            | `findByPrioridadeAndStatusNot(ALTA, RESOLVIDO)`       |
| `filter(status).count()` / `size()`       | `countByStatus(status)` / `count()`                   |
| `chamados.add(...)` + `AtomicLong`        | `repository.save(...)` + ID gerado pelo banco         |

### Como funciona a persistência no PostgreSQL

A classe `Chamado` é mapeada para a tabela `chamados` pelo **Hibernate**, a implementação JPA usada pelo Spring Data. Cada atributo vira uma coluna; `@Id` + `@GeneratedValue(strategy = IDENTITY)` faz o PostgreSQL gerar o ID automaticamente; `@Enumerated(EnumType.STRING)` grava os enums pelo nome (`ALTA`, `EM_ANDAMENTO`), o que deixa o banco legível e não quebra se a ordem do enum mudar.

Com `spring.jpa.hibernate.ddl-auto=update`, o Hibernate cria a tabela na primeira execução e, nas seguintes, apenas a ajusta se a entidade mudar, **sem apagar os dados**. Quando o controller chama `save`, `findById`, `delete` etc., o Hibernate gera o SQL (`INSERT`, `SELECT`, `UPDATE`, `DELETE`) e o executa pela conexão JDBC configurada no `application.properties`. Como os dados ficam gravados no banco (e, com Docker, no volume `dados`), eles continuam disponíveis depois que a aplicação é reiniciada.

### Diferença entre entidade JPA e DTO

- A **entidade** (`Chamado`) representa a **tabela do banco**: tem `@Entity`, `@Id`, mapeamento das colunas e é gerenciada pelo Hibernate. É o modelo de persistência.
- O **DTO** (*Data Transfer Object*) representa o **contrato da API**, isto é, quais dados entram e saem em JSON. São `record`s simples, sem anotações JPA.
  - `ChamadoEntradaDTO` tem só o que o cliente pode informar (sem `id`) e as regras de validação (`@NotBlank`, `@NotNull`).
  - `ChamadoSaidaDTO` tem o que a API devolve, incluindo o `id`, e o método `de(Chamado)` que faz a conversão.

Separar os dois evita que o cliente envie campos que não deveria (como o `id`) e permite mudar a entidade (por exemplo, acrescentar uma coluna interna) sem alterar o JSON que os clientes já usam. O fluxo fica: **JSON → `ChamadoEntradaDTO` → `Chamado` (banco) → `ChamadoSaidaDTO` → JSON**.

### Como funcionam a atualização e a exclusão

Os dois usam o método auxiliar `buscarOu404`, que chama `findById` e, se o `Optional` vier vazio, lança `ResponseStatusException(HttpStatus.NOT_FOUND)`:

```java
private Chamado buscarOu404(Long id) {
    return repository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chamado não encontrado"));
}
```

- **PUT `/chamados/{id}`:** busca o chamado existente, altera seus campos com os setters a partir do `ChamadoEntradaDTO` e chama `save`. Como a entidade já tem ID, o `save` faz um `UPDATE` no mesmo registro, em vez de um `INSERT`. O ID nunca é alterado. Retorna **200** com o chamado atualizado ou **404** se o ID não existir.
- **DELETE `/chamados/{id}`:** busca o chamado e o passa para `repository.delete`, que executa o `DELETE` no banco. Retorna **204 No Content** (sucesso sem corpo) ou **404** se o ID não existir.
