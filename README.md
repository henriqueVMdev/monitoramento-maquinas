# Monitoramento de Máquinas Industriais – CloudTech Solutions

API REST em **Java 21 + Spring Boot 4** para monitorar máquinas industriais: cadastro, consulta, atualização e exclusão de máquinas, registro e consulta do histórico de produção e consumo de energia.

Projeto da Situação de Aprendizagem *Backend, DevOps e Computação em Nuvem* (Parte 1).

- **Repositório:** https://github.com/henriqueVMdev/monitoramento-maquinas
- **API publicada (Render):** https://monitoramento-maquinas.onrender.com
- **Relatório:** [RELATORIO.md](RELATORIO.md)

## Estrutura do repositório

```
monitoramento-maquinas/
├── src/main/java/br/senai/monitoramento/
│   ├── models/
│   │   ├── Maquinas.java              # máquina (id, nome, tipo, setor, status)
│   │   └── Producao.java              # registro de produção e consumo
│   ├── controller/
│   │   └── MaquinaControllers.java    # todos os endpoints
│   ├── repository/
│   │   └── MaquinaRepository.java     # leitura e escrita dos arquivos JSON
│   └── MonitoramentoMaquinasApplication.java
├── src/main/resources/application.properties
├── tests/                             # testes JUnit 5 + MockMvc
├── README.md
├── RELATORIO.md
├── .gitignore
├── pom.xml
└── .github/workflows/pipeline.yml     # pipeline de CI
```

A pasta `tests/` segue a estrutura pedida no enunciado. Como o Maven procura testes em `src/test/java` por padrão, o `pom.xml` aponta para ela com `<testSourceDirectory>tests</testSourceDirectory>`.

## Como executar

Requisitos: Java 21 ou superior. O Maven não precisa estar instalado, o projeto traz o Maven Wrapper (`mvnw`).

```bash
./mvnw spring-boot:run          # sobe a API em http://localhost:8080
./mvnw test                     # roda os testes automatizados
./mvnw clean package            # compila, testa e gera target/monitoramento-maquinas-1.0.0.jar
java -jar target/monitoramento-maquinas-1.0.0.jar
```

No Windows use `mvnw.cmd` no lugar de `./mvnw`.

### Variáveis de ambiente

| Variável | Padrão | Para que serve |
|---|---|---|
| `PORT` | `8080` | Porta HTTP. O Render define essa variável automaticamente. |
| `DADOS_DIR` | `dados` | Pasta onde ficam `maquinas.json` e `producao.json`. |

## Endpoints

| Método | Rota | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| GET | `/` | Página inicial (boas-vindas) | 200 | – |
| GET | `/status` | Status da aplicação (RF05) | 200 | – |
| GET | `/versao` | Nome e versão da aplicação | 200 | – |
| GET | `/maquinas` | Lista as máquinas cadastradas (RF03) | 200 | – |
| GET | `/maquinas/{id}` | Consulta uma máquina | 200 | 404 |
| POST | `/maquinas/cadastro` | Cadastra uma máquina (RF01) | 201 | 400 |
| PUT | `/maquinas/{id}` | Atualiza uma máquina | 200 | 400, 404 |
| DELETE | `/maquinas/{id}` | Remove uma máquina | 200 | 404 |
| POST | `/producao` | Registra produção e consumo (RF02) | 201 | 400 |
| GET | `/producao` | Histórico de produção e consumo (RF04) | 200 | – |
| GET | `/producao?maquinaId={id}` | Histórico de uma máquina | 200 | – |

### Exemplos

**GET /status**
```json
{ "status": "online", "mensagem": "Aplicação de monitoramento em execução" }
```

**GET /versao**
```json
{ "aplicacao": "monitoramento-maquinas", "versao": "1.0.0" }
```

**POST /maquinas/cadastro** (corpo, sem id)
```json
{ "nome": "Máquina CNC 01", "tipo": "CNC", "setor": "Usinagem", "status": "em operação" }
```
Resposta `201 Created`:
```json
{ "id": 1, "nome": "Máquina CNC 01", "tipo": "CNC", "setor": "Usinagem", "status": "em operação" }
```

**PUT /maquinas/1** (mesmo formato do cadastro) → `200 OK` com a máquina atualizada.

**DELETE /maquinas/1** → `200 OK`
```json
{ "mensagem": "Máquina 1 removida" }
```

**POST /producao**
```json
{ "maquinaId": 1, "consumoKw": 12.5, "horarioAcionamento": "08:30", "pecasProduzidas": 150 }
```
Resposta `201 Created` com o registro gravado. Se a máquina não existir ou faltar algum campo, a resposta é `400` com uma mensagem explicando o erro.

**GET /producao?maquinaId=1**
```json
[ { "maquinaId": 1, "consumoKw": 12.5, "horarioAcionamento": "08:30", "pecasProduzidas": 150 } ]
```

## Testes

`tests/br/senai/monitoramento/MaquinaControllersTest.java` usa `@SpringBootTest` + `@AutoConfigureMockMvc` e cobre os itens mínimos do enunciado:

| Item | Teste |
|---|---|
| a) página inicial responde | `paginaInicialRespondeComBoasVindas` |
| b) `/status` online | `statusRetornaAplicacaoOnline` |
| c) cadastrar máquina | `cadastraMaquina`, `cadastroSemCamposObrigatoriosRetorna400` |
| d) listar máquinas | `listaMaquinasCadastradas` |
| e) registrar produção | `registraProducao`, `producaoDeMaquinaInexistenteRetorna400` |
| f) códigos HTTP | `versaoRetorna200`, `maquinaInexistenteRetorna404`, `atualizaMaquina`, `removeMaquina`, `naoReaproveitaIdDeMaquinaRemovidaComProducao` |

Os testes gravam em `target/dados-teste`, separado dos dados reais.

## Integração contínua

`.github/workflows/pipeline.yml` roda em todo push e pull request para `main` e `develop`: baixa o código, configura o Java 21, executa `mvn -B clean package` (compilação + testes + geração do `.jar`) e publica o `.jar` como artefato da execução. Se um teste falhar, o pipeline fica vermelho e o PR não deve ser integrado.

## Deploy no Render

1. Em [render.com](https://render.com), entre com o GitHub e clique em **New → Web Service**.
2. Escolha o repositório **monitoramento-maquinas**, branch **main**. O Render detecta o `Dockerfile` e usa o runtime **Docker**.
3. Plano **Free** e **Create Web Service**. O Render monta a imagem (compila com Maven e gera o `.jar`) e sobe a aplicação.
4. A porta vem da variável `PORT`, que o Render define sozinho (`server.port=${PORT:8080}`). Não é preciso configurar nada.
5. A URL pública aparece no topo do serviço (`https://monitoramento-maquinas.onrender.com` ou parecida).
6. Com **Auto-Deploy** ligado, cada merge na `main` publica uma nova versão.

No plano gratuito o serviço "dorme" depois de 15 minutos sem acesso; a primeira requisição depois disso demora cerca de um minuto para responder.

## Fluxo de versionamento

- `main`: versão estável, publicada no Render.
- `develop`: integração das funcionalidades.
- `feature/*` e `fix/*`: uma branch por funcionalidade, integrada na `develop` por pull request.

Branches usadas: `feature/models-maquinas`, `feature/persistencia-arquivos`, `feature/status-versao`, `feature/cadastro-maquinas`, `feature/atualizacao-exclusao`, `feature/producao`, `feature/testes`, `feature/pipeline`, `feature/deploy-railway`, `feature/deploy-render`, `fix/id-maquina-removida`, `docs/readme-relatorio`.

## Decisões tomadas onde o enunciado não define

- **Armazenamento:** arquivos JSON na pasta `DADOS_DIR`, lidos ao iniciar e regravados a cada alteração. Não foi pedido banco de dados, e o arquivo evita perder tudo a cada reinício. No Render o disco do container é temporário: um novo deploy começa com os dados vazios, a não ser que se monte um disco persistente (plano pago do Render) e aponte `DADOS_DIR` para ele.
- **PUT e DELETE:** o enunciado pede atualização e exclusão, mas não define as rotas. Foram criadas `PUT /maquinas/{id}` e `DELETE /maquinas/{id}`.
- **Código do cadastro:** `201 Created`, igual ao que a Parte 2 exige para cadastro.
- **`/versao`:** devolve o nome e a versão definidos no `pom.xml`.
- **`horarioAcionamento`:** texto no formato `HH:mm`, igual ao exemplo do enunciado.
