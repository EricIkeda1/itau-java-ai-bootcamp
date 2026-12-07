# Budgeting API com Spring AI

API de controle de gastos desenvolvida como etapa final da trilha de Spring Boot da DIO. A aplicação permite registrar e consultar transações financeiras por REST e por comandos de voz, utilizando Spring AI e modelos da OpenAI.

## Funcionalidades

- Cadastro de transações financeiras.
- Consulta de transações por categoria.
- Resumo geral dos gastos, com total acumulado e valores agrupados por categoria.
- Assistente por voz: recebe áudio, transcreve a fala, interpreta a solicitação, aciona ferramentas da aplicação e retorna uma resposta em áudio MP3.
- Validação dos dados antes da persistência.
- Respostas de erro HTTP padronizadas para requisições inválidas.

## Tecnologias

- Java 25 e Spring Boot 4
- Spring AI 2.0.0-M4
- Gradle
- MySQL 9, Spring Data JPA e Hibernate
- Docker Compose
- OpenAI API: GPT-4o-mini, Whisper-1 e GPT-4o-mini-TTS
- JUnit 5 e Mockito para testes automatizados

## Arquitetura

O código está separado em três áreas principais:

- `domain`: entidades, categorias e contrato do repositório.
- `application`: casos de uso, validações e objetos de entrada/saída.
- `infrastructure`: endpoints REST, integração com Spring AI e persistência JPA.

Os casos de uso de registro, consulta por categoria e resumo financeiro são reutilizados pela API e pelo assistente de IA. O *tool calling* permite que o modelo solicite essas operações, mas os dados financeiros são obtidos e calculados pela aplicação.

## Como executar

### Pré-requisitos

- JDK 25
- Docker Desktop em execução
- Chave de API da OpenAI com faturamento configurado

### 1. Entre na pasta do módulo

No PowerShell, a partir da raiz do repositório:

```powershell
cd .\05-spring-ai
```

### 2. Configure a chave da OpenAI

Crie uma chave em https://platform.openai.com/api-keys e configure-a na sessão atual do terminal:

```powershell
$env:OPENAI_API_KEY = "SUA_CHAVE_OPENAI"
```

Não coloque a chave no código-fonte, em arquivos versionados ou em mensagens públicas. Para outro terminal, configure a variável novamente.

### 3. Inicie o banco de dados

```powershell
docker compose up -d
docker compose ps
```

O MySQL é exposto na porta `3307` do computador e utiliza o banco `transaction`. As credenciais locais padrão estão no `compose.yml`. Em outro ambiente, configure `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`.

### 4. Inicie a aplicação

```powershell
.\gradlew.bat bootRun
```

Quando a inicialização terminar, a API estará disponível em `http://localhost:8080`.

## Endpoints REST

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/transactions` | Cadastra uma transação |
| GET | `/transactions/{category}` | Lista transações de uma categoria |
| GET | `/transactions/summary` | Retorna o resumo geral dos gastos |
| POST | `/transactions/ai` | Recebe áudio e retorna resposta em MP3 |

Categorias aceitas: `GROCERIES`, `PHARMA` e `AUTO`.

### Cadastrar uma transação

Exemplo de requisição para `POST /transactions`:

```json
{
  "description": "Compras no mercado",
  "category": "GROCERIES",
  "amount": 2590
}
```

O campo `amount` é informado em centavos. Portanto, `2590` representa R$ 25,90.

A descrição é obrigatória e aceita até 120 caracteres. O valor precisa ser maior que zero e a categoria deve corresponder a uma das opções disponíveis.

### Consultar por categoria

Exemplo: `GET /transactions/GROCERIES`.

### Consultar resumo financeiro

Exemplo: `GET /transactions/summary`.

O resumo apresenta a quantidade de transações, o valor total e os totais agrupados por categoria. Atualmente, o cálculo considera todas as transações cadastradas, sem filtro por período.

### Assistente por voz

Envie um arquivo de áudio no campo multipart `file` para `POST /transactions/ai`. O áudio deve conter uma solicitação em português, como registrar um gasto ou consultar despesas. A aplicação transcreve o áudio, envia o texto ao modelo, permite que ele acione as ferramentas registradas e converte a resposta em MP3.

O assistente foi orientado a não inventar valores ou transações e a confirmar um registro somente após o retorno da ferramenta.

## Validações e tratamento de erros

O caso de uso de cadastro verifica:

- Dados da transação obrigatórios.
- Descrição não vazia e com até 120 caracteres.
- Valor maior que zero.
- Categoria obrigatória.

Quando uma dessas regras é violada, a API retorna HTTP 400 com uma resposta de erro no formato `ProblemDetail`, em vez de persistir dados inválidos.

## Testes automatizados

Execute na pasta `05-spring-ai`:

```powershell
.\gradlew.bat test
```

Os testes unitários cobrem o cadastro válido, a rejeição de dados inválidos e o cálculo do resumo financeiro, inclusive quando não existem transações. O teste de contexto usa uma chave fictícia apenas para inicializar o contexto Spring; ele não realiza chamadas reais à OpenAI.

## Melhorias implementadas neste desafio

- Configuração do MySQL por variáveis de ambiente, preservando valores locais compatíveis com o Docker Compose.
- Chave fictícia no teste de contexto para não exigir credencial real durante essa inicialização.
- Validações no caso de uso de cadastro antes de salvar no banco.
- Tratamento padronizado de erros de validação com HTTP 400.
- Novo resumo financeiro com total geral, quantidade de registros e valores por categoria.
- Nova ferramenta Spring AI para o assistente consultar o resumo financeiro.
- Orientações do assistente aprimoradas para reduzir respostas inventadas e esclarecer como categorizar e registrar gastos.
- Testes unitários para regras de cadastro e cálculo do resumo.

## Próximas evoluções

- Consultas por período, incluindo resumos mensais.
- Paginação e ordenação do histórico de transações.
- Novas categorias e filtros combinados.
- Testes de integração dos endpoints e da persistência.
- Testes automatizados do fluxo de IA com dependências simuladas.

## Aprendizados

- Integração de modelos de linguagem com Spring AI.
- Transcrição de áudio e conversão de texto em fala.
- *Tool calling* para conectar o modelo a casos de uso da aplicação.
- Separação de responsabilidades entre domínio, aplicação e infraestrutura.
- Persistência com Spring Data JPA e MySQL.
- Validação de dados, tratamento de erros e testes unitários.
- Configuração de ambiente com Docker Compose e variáveis de ambiente.

## Referências

- [Spring AI - Documentação oficial](https://docs.spring.io/spring-ai/reference/index.html)
- [OpenAI Platform](https://platform.openai.com/)
- [Spring Boot - Documentação oficial](https://docs.spring.io/spring-boot/index.html)
