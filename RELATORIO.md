# Relatório – API de Monitoramento de Máquinas Industriais

**Situação de Aprendizagem:** Backend, DevOps e Computação em Nuvem – Parte 1
**Aluno:** Henrique de Paula Valim Melo
**Repositório:** https://github.com/henriqueVMdev/monitoramento-maquinas
**API publicada:** https://monitoramento-maquinas.onrender.com

> Os prints ficam em `docs/prints/`.
> Os prints das requisições foram feitos no Thunder Client (VS Code) em 04/12/2026 e mostram método, URL, status HTTP e corpo da resposta. Os prints dos testes são do terminal do VS Code com `./mvnw test`.

---

## 1. Fluxo DevOps implementado

```mermaid
flowchart LR
    A[feature/* no computador] -->|git push| B[Pull Request para develop]
    B --> C{GitHub Actions<br/>build + testes + .jar}
    C -->|falhou| A
    C -->|passou| D[merge em develop]
    D -->|PR develop → main| E{GitHub Actions}
    E -->|passou| F[merge em main]
    F -->|deploy automático| G[Render<br/>URL pública]
    G --> H[/status e testes<br/>no Thunder Client/]
```

| Etapa | Ferramenta | O que acontece |
|---|---|---|
| Código | Java 21 + Spring Boot 4 | API REST com models, controller e repository separados |
| Versionamento | Git + GitHub | uma branch por funcionalidade, PR para `develop`, PR de `develop` para `main` |
| Testes | JUnit 5 + MockMvc | 13 testes automáticos dos endpoints e códigos HTTP |
| Integração contínua | GitHub Actions (`pipeline.yml`) | a cada push/PR: compila, testa e gera o `.jar` |
| Entrega/deploy | Render | cada merge em `main` gera um novo deploy automático |
| Monitoramento | endpoint `/status` | responde `online` enquanto a aplicação está no ar |

### Integração contínua x entrega contínua

- **Integração contínua (CI):** toda alteração enviada ao repositório é compilada e testada automaticamente. Aqui é o `pipeline.yml`: se um teste quebrar, o PR fica vermelho e o erro aparece antes de chegar na `main`.
- **Entrega/implantação contínua (CD):** o código aprovado vai para produção sem passos manuais. Aqui é o Render, ligado à branch `main`: o merge dispara o build e a publicação da nova versão.
- O **deploy automatizado** substitui a cópia manual de arquivos para o servidor, que era um dos problemas da CloudTech.

---

## 2. Requisitos atendidos

| Requisito | Onde | Situação |
|---|---|---|
| RF01 – Cadastrar máquina | `POST /maquinas/cadastro` | ✅ |
| RF02 – Registrar produção | `POST /producao` | ✅ |
| RF03 – Consultar máquinas | `GET /maquinas` | ✅ |
| RF04 – Consultar produção | `GET /producao` | ✅ |
| RF05 – Status | `GET /status` | ✅ |
| Página inicial e versão | `GET /`, `GET /versao` | ✅ |
| Atualização e exclusão | `PUT` e `DELETE /maquinas/{id}` | ✅ |
| Pasta `models` com `Maquinas` e pasta `controller` com `MaquinaControllers` | `src/main/java/br/senai/monitoramento` | ✅ |
| Testes MockMvc (itens a–f) | `tests/` | ✅ 13 testes |
| Branches `main`, `develop`, `feature/*` e PRs | GitHub | ✅ |
| Pipeline com build, testes e `.jar` | `.github/workflows/pipeline.yml` | ✅ |
| Deploy no Render | Render | ✅ |

A documentação completa dos endpoints, com exemplos, está no [README](README.md#endpoints).

---

## 3. Evidências

### a) Repositório Git
![Repositório](docs/prints/a-repositorio.png)

### b) Histórico de commits
![Commits](docs/prints/b-commits.png)

Cada commit corresponde a uma funcionalidade e usa prefixo (`feat`, `fix`, `test`, `ci`, `docs`, `chore`).

### c) Branches e pull requests
![Branches](docs/prints/c-branches.png)
![Pull requests](docs/prints/c-pull-requests.png)

### d) Testes automatizados
![Testes](docs/prints/d-testes.png)

Saída de `./mvnw test`:
```
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### e) Pipeline executado com sucesso
![GitHub Actions](docs/prints/e-pipeline.png)

### f) Requisições GET, POST, PUT e DELETE no Thunder Client

| # | Método | URL | Corpo | Esperado |
|---|---|---|---|---|
| 1 | GET | `/` | – | 200 |
| 2 | GET | `/status` | – | 200, `online` |
| 3 | GET | `/versao` | – | 200 |
| 4 | POST | `/maquinas/cadastro` | `{"nome":"Máquina CNC 01","tipo":"CNC","setor":"Usinagem","status":"em operação"}` | 201 |
| 5 | GET | `/maquinas` | – | 200, lista |
| 6 | GET | `/maquinas/1` | – | 200 |
| 7 | PUT | `/maquinas/1` | `{"nome":"Máquina CNC 01","tipo":"CNC","setor":"Usinagem","status":"em manutenção"}` | 200 |
| 8 | POST | `/producao` | `{"maquinaId":1,"consumoKw":12.5,"horarioAcionamento":"08:30","pecasProduzidas":150}` | 201 |
| 9 | GET | `/producao?maquinaId=1` | – | 200, histórico |
| 10 | DELETE | `/maquinas/1` | – | 200 |
| 11 | GET | `/maquinas/1` | – | 404 |

![1 - GET /](docs/prints/f-01-get-inicio.png)
![2 - GET /status](docs/prints/f-02-get-status.png)
![3 - GET /versao](docs/prints/f-03-get-versao.png)
![4 - POST /maquinas/cadastro](docs/prints/f-04-post-cadastro.png)
![5 - GET /maquinas](docs/prints/f-05-get-maquinas.png)
![6 - GET /maquinas/1](docs/prints/f-06-get-maquina-id.png)
![7 - PUT /maquinas/1](docs/prints/f-07-put-maquina.png)
![8 - POST /producao](docs/prints/f-08-post-producao.png)
![9 - GET /producao?maquinaId=1](docs/prints/f-09-get-producao.png)
![10 - DELETE /maquinas/1](docs/prints/f-10-delete-maquina.png)
![11 - GET /maquinas/1 (404)](docs/prints/f-11-get-404.png)

### g) Aplicação acessível no Render
![Render](docs/prints/g-render.png)

### h) Endpoint /status
![Status](docs/prints/h-status.png)

### i) Explicação oral
Roteiro: seção 1 (diagrama do fluxo e diferença entre CI e CD), depois as respostas da seção 4.

---

## 4. Respostas às perguntas

**a) Como o controle de versão contribui para a rastreabilidade do projeto?**
Cada alteração fica registrada com autor, data e mensagem. Como cada funcionalidade foi feita numa branch própria e entrou por pull request, dá para saber quando e por que algo mudou. Um exemplo do projeto: o PR #10 (`fix/id-maquina-removida`) registra o problema encontrado no teste manual e a correção. Se uma versão der problema, dá para comparar ou voltar para a anterior.

**b) Qual é a importância dos testes automatizados em um processo de CI/CD?**
Eles são o filtro do pipeline. Sem testes, o CI só confirmaria que o código compila. Com os 13 testes MockMvc, cada push verifica se os endpoints continuam devolvendo os dados e os códigos HTTP certos. Se algo quebrar, o pipeline falha e a alteração não chega à `main` nem ao Render.

**c) Como o Docker ajuda a padronizar o ambiente da aplicação?**
O Docker empacota a aplicação junto com o ambiente que ela precisa (sistema, versão do Java, configurações) numa imagem. A mesma imagem roda igual no computador do desenvolvedor, no CI e no servidor, o que acaba com o "na minha máquina funciona". Neste projeto o `Dockerfile` compila a aplicação numa imagem com Maven e Java 21 e gera uma imagem final só com o Java e o `.jar`; é essa imagem que o Render executa.

**d) Quais etapas foram automatizadas no pipeline?**
Download do código, configuração do Java 21 com cache do Maven, compilação, execução dos testes, geração do `.jar` e publicação do `.jar` como artefato. Fora do GitHub Actions, o deploy também é automático: o Render publica a nova versão a cada merge na `main`.

**e) Como o monitoramento contribui para melhorar a disponibilidade da aplicação?**
Com monitoramento, a equipe descobre que a aplicação caiu ou está lenta antes do cliente reclamar. O endpoint `/status` é a forma básica disso: uma ferramenta pode chamá-lo de tempos em tempos e avisar quando ele parar de responder `online`. O Render também mostra logs e uso de CPU e memória, que ajudam a achar a causa.

**f) Quais problemas poderiam ocorrer se o deploy continuasse sendo manual?**
Esquecer um passo, publicar uma versão sem testar, publicar versões diferentes em servidores diferentes, demorar para corrigir uma falha e não saber exatamente qual versão está em produção. Eram justamente os problemas da CloudTech: falhas frequentes, atrasos e dificuldade de achar a origem dos erros.

**g) Como a equipe poderia melhorar o processo DevOps em uma próxima versão?**
- Usar um banco de dados gerenciado (por exemplo PostgreSQL no Render) no lugar dos arquivos JSON, porque o disco do container é apagado a cada deploy.
- Proteger a `main` no GitHub, exigindo o pipeline verde e revisão antes do merge.
- Adicionar um ambiente de homologação ligado à `develop`.
- Monitorar o `/status` com alertas automáticos e medir cobertura de testes no pipeline.

---

## 5. Problemas encontrados e decisões

- **Id reaproveitado:** no teste manual, depois de remover a única máquina, a próxima cadastrada recebia o mesmo id e herdava o histórico de produção da removida. Corrigido no PR #10, com um teste novo.
- **Porta no Render:** o Render define a porta pela variável `PORT`. A aplicação lê essa variável (`server.port=${PORT:8080}`) e usa 8080 quando roda localmente.
- **Dados em arquivo:** a gravação em JSON atende ao requisito de ler e escrever arquivos com Spring Boot e mantém os dados entre reinícios, mas um novo deploy no Render começa vazio. A pasta pode ser trocada pela variável `DADOS_DIR` (por exemplo, para um volume persistente).
- **Rotas de PUT e DELETE:** o enunciado pede atualização e exclusão sem definir as rotas. Foram usadas `PUT /maquinas/{id}` e `DELETE /maquinas/{id}`.
