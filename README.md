# API REST — Gerenciamento de Chamados de Suporte Técnico

Trabalho 01 da disciplina **Linguagens para Aplicação Comercial** (UFBA, 2026.2) — Prof. Joselito Júnior.

**Integrantes:**
- _Nome completo do integrante 1_
- _Nome completo do integrante 2_
- _Nome completo do integrante 3_

API REST desenvolvida em **Java + Spring Boot** para registrar, consultar e acompanhar chamados de suporte técnico (computadores, impressoras, redes e contas de acesso). Os dados ficam **em memória**, em uma coleção Java.

---

## Tecnologias

- Java 21+ (testado com Java 23)
- Spring Boot 4.1.1 (`spring-boot-starter-webmvc`)
- Jackson (conversão Java ↔ JSON, incluído no starter web)
- Maven (via Maven Wrapper `mvnw`, não é preciso instalar o Maven)

## Como executar

```bash
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`. Para usar outra porta:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

Ou gerando o `.jar`:

```bash
./mvnw package
java -jar target/chamados-0.0.1-SNAPSHOT.jar
```

Para reproduzir todos os testes de demonstração (com a API rodando):

```bash
./testes.sh          # porta 8080
./testes.sh 8081     # outra porta
```

> Execute o script com a API recém-iniciada: o teste de verificação espera que o chamado cadastrado receba o ID 13.

## Estrutura do projeto

```
src/main/java/br/ufba/matc76/chamados/
├── ChamadosApplication.java        # classe principal (@SpringBootApplication)
├── controller/
│   └── ChamadoController.java      # endpoints REST + lista em memória
└── model/
    ├── Chamado.java                # record com os dados do chamado
    ├── Prioridade.java             # enum BAIXA, MEDIA, ALTA
    ├── Status.java                 # enum ABERTO, EM_ANDAMENTO, RESOLVIDO
    └── Resumo.java                 # record de resposta do /resumo
```

## Modelo

| Campo         | Tipo         | Descrição                                   |
|---------------|--------------|---------------------------------------------|
| `id`          | `Long`       | Identificador único, gerado pela API        |
| `titulo`      | `String`     | Descrição resumida da solicitação           |
| `solicitante` | `String`     | Pessoa responsável pela abertura            |
| `setor`       | `String`     | Departamento de origem                      |
| `prioridade`  | `Prioridade` | `BAIXA`, `MEDIA` ou `ALTA`                  |
| `status`      | `Status`     | `ABERTO`, `EM_ANDAMENTO` ou `RESOLVIDO`     |

A aplicação inicia com **12 chamados fictícios** distribuídos entre os setores Financeiro, RH, Comercial, Jurídico, TI e Marketing, com todas as prioridades e status.

## Endpoints

| Método | Rota                                 | Descrição                                            |
|--------|--------------------------------------|------------------------------------------------------|
| GET    | `/chamados`                          | Lista todos os chamados                              |
| GET    | `/chamados/{id}`                     | Consulta um chamado pelo ID (404 se não existir)     |
| GET    | `/chamados/setor?nome=financeiro`    | Filtra por setor (ignora maiúsculas/minúsculas)      |
| GET    | `/chamados/prioridade?nivel=alta`    | Filtra por prioridade (ignora maiúsculas/minúsculas) |
| GET    | `/chamados/busca?texto=impressora`   | Busca por trecho do título (ignora maiúsculas/minúsculas) |
| GET    | `/chamados/criticos`                 | Prioridade `ALTA` **e** status diferente de `RESOLVIDO` |
| GET    | `/chamados/resumo`                   | Quantidade de chamados por status e total geral      |
| POST   | `/chamados`                          | Cadastra um chamado, gera o ID e retorna **201**     |

**Corpo do POST:**

```json
{
  "titulo": "Impressora sem toner",
  "solicitante": "Marina Oliveira",
  "setor": "Financeiro",
  "prioridade": "ALTA",
  "status": "ABERTO"
}
```

- `titulo`, `solicitante`, `setor` e `prioridade` são obrigatórios (caso contrário, retorna **400 Bad Request**).
- `status` é opcional; se omitido, o chamado começa como `ABERTO`.
- Um `id` enviado no corpo é ignorado: o identificador é sempre gerado pela API.
- Os valores de `prioridade` e `status` devem ser escritos como no enum (em maiúsculas).

---

## Testes e demonstração

As requisições abaixo foram executadas com `curl` (script [`testes.sh`](testes.sh)). A saída completa está em [`evidencias.txt`](evidencias.txt). Na execução registrada a API rodou na porta 8081.

### 1. Listar todos os chamados

```bash
curl -i http://localhost:8080/chamados
```

```
HTTP/1.1 200
Content-Type: application/json

[{"id":1,"titulo":"Impressora não imprime","solicitante":"Ana Souza","setor":"Financeiro","prioridade":"MEDIA","status":"ABERTO"},
 {"id":2,"titulo":"Computador não liga","solicitante":"Bruno Lima","setor":"RH","prioridade":"ALTA","status":"EM_ANDAMENTO"},
 ... (12 chamados no total) ...
 {"id":12,"titulo":"VPN não conecta","solicitante":"Lucas Ferreira","setor":"TI","prioridade":"ALTA","status":"EM_ANDAMENTO"}]
```

**Explicação:** retorna a lista completa com os 12 chamados carregados na inicialização, convertidos para um array JSON.

### 2. Consultar chamado por ID

```bash
curl -i http://localhost:8080/chamados/3
```

```
HTTP/1.1 200
{"id":3,"titulo":"Sem acesso à rede Wi-Fi","solicitante":"Carla Mendes","setor":"Comercial","prioridade":"ALTA","status":"ABERTO"}
```

**Explicação:** o `{id}` da URL é lido com `@PathVariable` e o chamado correspondente é retornado como objeto JSON.

### 3. Consultar ID inexistente (sem correspondência)

```bash
curl -i http://localhost:8080/chamados/999
```

```
HTTP/1.1 404
```

**Explicação:** nenhum chamado tem ID 999, então o controller responde `404 Not Found` via `ResponseEntity.notFound()`.

### 4. Filtrar por setor (com maiúsculas)

```bash
curl -i "http://localhost:8080/chamados/setor?nome=FINANCEIRO"
```

```
HTTP/1.1 200
[{"id":1,"titulo":"Impressora não imprime",...,"setor":"Financeiro",...},
 {"id":4,"titulo":"Reset de senha do e-mail",...,"setor":"Financeiro",...},
 {"id":10,"titulo":"Cabo de rede danificado",...,"setor":"Financeiro",...}]
```

**Explicação:** mesmo escrito `FINANCEIRO`, os três chamados do setor "Financeiro" são encontrados, porque a comparação usa `equalsIgnoreCase`.

### 5. Filtrar por setor sem correspondência

```bash
curl -i "http://localhost:8080/chamados/setor?nome=logistica"
```

```
HTTP/1.1 200
[]
```

**Explicação:** não há chamados do setor "Logística", então a API retorna uma lista vazia (e não um erro).

### 6. Filtrar por prioridade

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

**Explicação:** `alta` (minúsculo) é comparado com o nome do enum `ALTA` ignorando maiúsculas/minúsculas; retorna os 5 chamados de prioridade alta, inclusive o já resolvido.

### 7. Buscar pelo título

```bash
curl -i "http://localhost:8080/chamados/busca?texto=Impressora"
```

```
HTTP/1.1 200
[{"id":1,"titulo":"Impressora não imprime",...},
 {"id":5,"titulo":"Impressora com papel atolado",...}]
```

**Explicação:** a busca verifica se o título contém o texto, convertendo ambos para minúsculas com `toLowerCase().contains(...)`.

### 8. Buscar pelo título sem correspondência

```bash
curl -i "http://localhost:8080/chamados/busca?texto=projetor"
```

```
HTTP/1.1 200
[]
```

**Explicação:** nenhum título contém "projetor", então o resultado é uma lista vazia.

### 9. Listar chamados críticos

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

**Explicação:** combina os dois critérios (prioridade `ALTA` **e** status diferente de `RESOLVIDO`). O chamado 6 tem prioridade alta, mas fica de fora por já estar resolvido.

### 10. Resumo por status

```bash
curl -i http://localhost:8080/chamados/resumo
```

```
HTTP/1.1 200
{"abertos":4,"emAndamento":5,"resolvidos":3,"total":12}
```

**Explicação:** conta os chamados de cada status e o total geral. O record `Resumo` é convertido automaticamente em JSON.

### 11. Cadastrar novo chamado

```bash
curl -i -X POST http://localhost:8080/chamados \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Impressora sem toner","solicitante":"Marina Oliveira","setor":"Financeiro","prioridade":"ALTA","status":"ABERTO"}'
```

```
HTTP/1.1 201
{"id":13,"titulo":"Impressora sem toner","solicitante":"Marina Oliveira","setor":"Financeiro","prioridade":"ALTA","status":"ABERTO"}
```

**Explicação:** o JSON do corpo é convertido em `Chamado` (`@RequestBody`), a API gera o ID 13, adiciona o chamado à lista e responde `201 Created`.

### 12. Verificar o chamado cadastrado

```bash
curl -i http://localhost:8080/chamados/13
```

```
HTTP/1.1 200
{"id":13,"titulo":"Impressora sem toner","solicitante":"Marina Oliveira","setor":"Financeiro","prioridade":"ALTA","status":"ABERTO"}
```

**Explicação:** o chamado cadastrado no teste anterior agora pode ser consultado pelo ID gerado.

### 13. Resumo e críticos após o cadastro

```bash
curl -i http://localhost:8080/chamados/resumo
curl -i http://localhost:8080/chamados/criticos
```

```
HTTP/1.1 200
{"abertos":5,"emAndamento":5,"resolvidos":3,"total":13}

HTTP/1.1 200
[... ids 2, 3, 8, 12 ...,
 {"id":13,"titulo":"Impressora sem toner",...,"prioridade":"ALTA","status":"ABERTO"}]
```

**Explicação:** o novo chamado (ALTA/ABERTO) aumentou os abertos de 4 para 5, o total de 12 para 13, e passou a aparecer na lista de críticos.

### 14. Cadastro inválido (sem título)

```bash
curl -i -X POST http://localhost:8080/chamados \
  -H "Content-Type: application/json" \
  -d '{"solicitante":"Marina Oliveira","setor":"Financeiro","prioridade":"BAIXA"}'
```

```
HTTP/1.1 400
{"status":400,"erro":"Campos obrigatórios: titulo, solicitante, setor e prioridade"}
```

**Explicação:** sem o campo obrigatório `titulo`, a API lança `ResponseStatusException` com `400 Bad Request`. O método anotado com `@ExceptionHandler` no controller transforma a exceção nesse JSON com o motivo, e o chamado não é cadastrado.

---

## Análise técnica

### Como o Spring Boot recebe e processa requisições HTTP

O Spring Boot inicia um servidor web embutido (**Tomcat**) ao executar a classe anotada com `@SpringBootApplication`. Toda requisição HTTP que chega ao Tomcat é entregue ao **`DispatcherServlet`**, o controlador central do Spring MVC. Ele consulta os *handler mappings* para descobrir qual método de qual controller corresponde ao **método HTTP** (GET, POST...) e à **URL** da requisição, conforme as anotações `@RequestMapping`, `@GetMapping` e `@PostMapping`. Em seguida, extrai os dados da requisição (variáveis de caminho, parâmetros de consulta, corpo), chama o método, recebe o retorno e o transforma na resposta HTTP (status, cabeçalhos e corpo JSON) enviada ao cliente.

### Qual é a função do Controller na aplicação

O `ChamadoController` é a camada que **expõe a API**. A anotação `@RestController` indica que a classe trata requisições HTTP e que o retorno dos métodos deve ser escrito diretamente no corpo da resposta (e não interpretado como nome de uma página). `@RequestMapping("/chamados")` define o prefixo comum das rotas, e cada método mapeia um endpoint:

- `@PathVariable` lê partes da URL (`/chamados/{id}`);
- `@RequestParam` lê parâmetros de consulta (`?nome=financeiro`);
- `@RequestBody` lê o corpo JSON do POST;
- `@ResponseStatus(HttpStatus.CREATED)` e `ResponseEntity` controlam o código HTTP retornado (201, 404...);
- `@ExceptionHandler` converte erros (`ResponseStatusException`) em uma resposta JSON com o motivo.

Como o trabalho não exige camadas de Service/Repository, o controller também mantém a lista em memória e aplica as regras de filtragem com a API de *streams* do Java.

### Como ocorre a conversão entre objetos Java e JSON

A conversão é feita pela biblioteca **Jackson**, incluída no starter web e registrada pelo Spring como um `HttpMessageConverter`.

- **Java → JSON (serialização):** quando um método retorna um `Chamado`, uma `List<Chamado>` ou um `Resumo`, o Jackson lê os componentes do record (`id()`, `titulo()`...) e gera o JSON com os mesmos nomes de campo. Enums são escritos pelo nome (`"ALTA"`, `"EM_ANDAMENTO"`).
- **JSON → Java (desserialização):** no POST, o Spring lê o corpo da requisição (com `Content-Type: application/json`) e o Jackson cria um objeto `Chamado` usando o construtor do record, convertendo as strings `"ALTA"`/`"ABERTO"` nas constantes dos enums. Campos ausentes chegam como `null`.

### Por que os chamados cadastrados não permanecem após reiniciar a aplicação

Os chamados ficam em uma `List` Java (`CopyOnWriteArrayList`) que é um atributo do controller, ou seja, existem apenas na **memória RAM da JVM** enquanto o processo está rodando. Ao encerrar a aplicação, essa memória é liberada; ao iniciar de novo, o Spring cria um novo `ChamadoController`, e a lista é recriada somente com os 12 chamados fictícios definidos no código (e o contador de IDs volta ao início). Não há gravação em arquivo nem em banco de dados. Para que os dados persistissem, seria necessário usar um mecanismo de armazenamento permanente, como um banco de dados relacional (por exemplo, PostgreSQL com Spring Data JPA).
