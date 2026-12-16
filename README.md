# Biblioteca

API REST para gerenciar um acervo de biblioteca, usuários, empréstimos e reservas.
O acervo é organizado em livros e seus exemplares físicos. As operações de
circulação preservam o histórico e permitem acompanhar a disponibilidade.

## Tecnologias

- Java 21, Spring Boot, Spring Web MVC, Spring Data JPA e Bean Validation.
- PostgreSQL, Flyway e Hibernate.
- Docker e Docker Compose.
- Springdoc OpenAPI / Swagger UI, JUnit e Spring Test.

## Executar com Docker Compose

**Pré-requisitos:** Docker com o Compose disponível, portas `8080` e `5432`
livres e acesso à internet para baixar as imagens e dependências no primeiro build.

Na raiz do projeto, execute:

```shell
docker compose up --build
```

O Compose cria os contêineres da API e do PostgreSQL. A API aguarda o banco
ficar saudável; na inicialização, o Flyway valida o histórico e aplica as
migrações pendentes. A construção da imagem compila e empacota a aplicação, mas
não executa os testes.

- API: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>
- PostgreSQL: `localhost:5432`, banco `biblioteca`, usuário `postgres`.

Para consultar a API, abra <http://localhost:8080/livros>. Para acompanhar os
logs em outro terminal, execute `docker compose logs -f app`.

Para encerrar, pressione `Ctrl+C` e execute:

```shell
docker compose down
```

O banco persiste no volume `postgres_data` após o encerramento. A senha padrão
`postgres` é apenas para desenvolvimento local; pode ser substituída pela
variável de ambiente `POSTGRES_PASSWORD` **antes da primeira inicialização do
volume**. Alterar a variável depois não altera a senha já armazenada no banco.
As configurações padrão não são adequadas para produção.

> **Banco existente:** o Compose reutiliza o volume. Uma migration alterada
> depois de aplicada pode causar divergência de checksum no Flyway. Faça backup
> e verifique a compatibilidade das migrations antes de reutilizar dados; não
> use `repair` para encobrir diferenças de schema. Para recriar uma base
> descartável, `docker compose down --volumes` apaga **todos os dados do
> volume do projeto**; só use se puder perdê-los.

## Usar a API

A documentação interativa apresenta contratos, filtros, exemplos e erros.
Requisições pelo Swagger alteram o banco configurado; use uma base de testes e
substitua os UUIDs de exemplo por valores reais.

| Recurso | Operações |
|---|---|
| Livros | `POST /livros`, `GET /livros`, `GET /livros/{id}`, `PATCH /livros/{id}`, `DELETE /livros/{id}` |
| Usuários | `POST /usuarios`, `GET /usuarios`, `GET /usuarios/{id}`, `PUT /usuarios/{id}`, `DELETE /usuarios/{id}`, `GET /usuarios/{id}/reservas` |
| Exemplares | `POST /exemplares`, `GET /exemplares`, `GET /exemplares/{id}`, `PUT /exemplares/{id}`, `PATCH /exemplares/{id}/baixa` |
| Empréstimos | `POST /emprestimos`, `GET /emprestimos`, `GET /emprestimos/{id}`, `PATCH /emprestimos/{id}/devolucao` |
| Reservas | `POST /reservas`, `GET /reservas`, `GET /reservas/{id}`, `PATCH /reservas/{id}/cancelamento`, `PATCH /reservas/{id}/retirada` |
| Relatórios | `GET /relatorios/livros-mais-emprestados` e `GET /emprestimos?status=ATIVO` |

O ranking retorna até 20 livros. A listagem de empréstimos ativos informa o
livro e a previsão de devolução; o histórico de um usuário pode ser consultado
com `GET /emprestimos?usuarioId={id}`.

As listagens aceitam `page` (começa em 0), `size` (padrão 20, máximo 100) e
`sort`. A resposta contém `content` e metadados em `page`. Em livros, `titulo`
e `autor` aceitam busca parcial sem diferenciar maiúsculas de minúsculas; `isbn`
é exato e `disponivel` considera a existência de exemplar disponível. Para
exemplos e outros filtros, consulte o Swagger.

### Fluxo de circulação

1. Cadastre um livro, um usuário e um exemplar associado ao livro.
2. Crie um empréstimo com `usuarioId` e `livroId`; a API seleciona um exemplar
   disponível. Cada usuário pode ter no máximo um empréstimo ativo.
3. Quando não houver exemplar disponível, outro usuário pode reservar o livro.
   As reservas pendentes são atendidas em ordem de chegada.
4. Ao devolver o empréstimo, o exemplar é destinado à próxima reserva pendente
   ou volta a ficar disponível. A retirada de uma reserva disponibilizada é
   confirmada por `PATCH /reservas/{id}/retirada`, que cria um empréstimo.
5. A baixa do exemplar é uma remoção lógica e não é permitida com empréstimo
   ou reserva ativa.

O prazo de empréstimo é de 14 dias corridos. Uma reserva disponibilizada tem
prazo de retirada de três dias corridos e permanece válida durante toda a data
de expiração; um job verifica reservas vencidas a cada minuto. As datas de
negócio usam `AAAA-MM-DD` e o fuso `America/Sao_Paulo`; timestamps de auditoria
são instantes em UTC.

As respostas de erro incluem `timestamp`, `status`, `code`, `message` e, quando
aplicável, `details`. Erros de validação retornam `400`; recursos ausentes,
`404`; conflitos de regra ou integridade, `409`; e erros inesperados, `500`.

## Testes

Para executar a suíte automatizada, instale Java 21 e, na raiz do projeto,
utilize o Maven Wrapper:

```powershell
.\mvnw.cmd test
```

Em Linux ou macOS, use `./mvnw test`. Os testes configurados usam H2 em memória;
eles não substituem a validação das migrations e dos fluxos no PostgreSQL.

As collections do Postman estão na raiz:

- `Livros.postman_collection.json`: requisições agrupadas por recurso.
- `Biblioteca-fluxos.postman_collection.json`: fluxos de sucesso e erros.

Importe os arquivos no Postman e confira `baseUrl` como
`http://localhost:8080`. Para a collection de fluxos, execute cada pasta
integralmente e em ordem pelo Collection Runner, sem embaralhar. Os testes criam
e mantêm dados no banco, portanto use uma base de teste. Eles são sequenciais e
não verificam concorrência.

## Escopo e limitações

A API não possui autenticação ou autorização; destina-se a ambiente controlado
de desenvolvimento e avaliação. O Compose facilita execução em contêineres,
mas não constitui, por si só, uma solução validada de escalabilidade: múltiplas
instâncias precisam de revisão do job agendado, coordenação e testes de carga.
