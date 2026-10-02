# SPRINT 4 — REPLANEJAMENTO

## 1. Retrospectiva do 1º Bimestre

### Manter

- **Organização do desenvolvimento:** manter a divisão das atividades por etapas, permitindo acompanhar a evolução do sistema desde o planejamento até o protótipo.
- **Comunicação sobre o projeto:** manter o registro das decisões e alterações realizadas durante o desenvolvimento, facilitando o acompanhamento do que foi definido e implementado.
- **Documentação e modelagem:** manter a utilização de diagramas, descrição das funcionalidades e documentação do projeto para acompanhar a evolução do sistema.
- **Evolução incremental do sistema:** manter o desenvolvimento por funcionalidades, priorizando primeiro os recursos principais do ARM.

### Melhorar

- **Planejamento das tarefas:** detalhar melhor as atividades antes do início da Sprint, deixando mais claro o que deve ser concluído e acompanhado.
- **Validação das funcionalidades:** realizar uma conferência dos principais fluxos do sistema antes de considerar uma atividade concluída.
- **Revisão da interface:** melhorar a revisão visual das telas, principalmente em relação à organização das informações, consistência dos botões e adaptação a diferentes tamanhos de tela.
- **Organização do tempo:** melhorar a distribuição das tarefas ao longo da Sprint, evitando concentrar muitas atividades próximas ao prazo de entrega.

### Parar

- **Deixar correções para o final:** evitar acumular pequenos ajustes de interface e funcionamento para depois da conclusão das principais funcionalidades.
- **Considerar uma funcionalidade concluída sem uma validação mais abrangente:** embora as funcionalidades tenham sido testadas e validadas durante o desenvolvimento, é importante evitar considerá-las totalmente concluídas sem realizar uma conferência mais completa dos seus diferentes fluxos e possibilidades de uso.
- **Criar funcionalidades sem prioridade definida:** evitar adicionar novos recursos enquanto ainda existirem ajustes importantes nas funcionalidades já implementadas.

---

## 2. Ações de melhoria para a Sprint 4

### Ação 1 — Validação dos principais fluxos

**Responsável:** Samuel Vitor

**Objetivo:** revisar os fluxos de login, controle de acesso, cadastro de usuários, cadastro de recursos, vinculação de funcionários e consulta das informações agrícolas.

**Forma de verificação:** executar os fluxos no protótipo e registrar no checklist da Sprint se cada funcionalidade foi executada corretamente, sem erros visíveis.

### Ação 2 — Revisão da documentação e do repositório

**Responsável:** Samuel Vitor

**Objetivo:** conferir se README, documentos, diagramas e descrição do sistema estão alinhados com a versão atual do ARM.

**Forma de verificação:** comparar a documentação com o protótipo e confirmar no repositório que os arquivos necessários estão atualizados e organizados.

---

## 3. Atualização do Product Backlog

### Histórias concluídas

| Prioridade | História de usuário | Status |
|---|---|---|
| Alta | Como gerente, quero realizar login para acessar o sistema de acordo com meu perfil. | Concluída |
| Alta | Como gerente, quero cadastrar usuários para controlar os acessos do sistema. | Concluída |
| Alta | Como administrador, quero cadastrar funcionários para manter os dados da equipe. | Concluída |
| Alta | Como administrador, quero cadastrar recursos agrícolas para controlar os equipamentos da fazenda. | Concluída |
| Alta | Como administrador, quero alterar o status dos recursos para acompanhar sua disponibilidade. | Concluída |
| Alta | Como administrador, quero vincular funcionários aos recursos para registrar responsabilidades. | Concluída |
| Alta | Como gerente ou administrador, quero consultar sensores e telemetria para acompanhar as condições agrícolas. | Concluída |
| Alta | Como gerente ou administrador, quero consultar o clima e a previsão para apoiar o planejamento das operações. | Concluída |
| Alta | Como gerente ou administrador, quero visualizar o mapa agrícola para acompanhar os talhões e recursos. | Concluída |
| Alta | Como gerente ou administrador, quero consultar recomendações de irrigação para apoiar o uso dos recursos hídricos. | Concluída |
| Alta | Como gerente ou administrador, quero acompanhar operações autônomas para controlar as atividades da frota. | Concluída |
| Média | Como gerente ou administrador, quero consultar alertas para acompanhar situações que exigem atenção. | Concluída |
| Média | Como gerente ou administrador, quero consultar o histórico agrícola para acompanhar registros anteriores. | Concluída |
| Média | Como gerente ou administrador, quero gerar relatórios para consultar informações consolidadas da fazenda. | Concluída |

### Histórias planejadas para a Sprint 4

| Prioridade | História de usuário | Status |
|---|---|---|
| Alta | Como usuário, quero que os principais fluxos do sistema sejam revisados para utilizar o protótipo sem erros de navegação. | A Fazer |
| Alta | Como gerente ou administrador, quero consultar os módulos principais com informações organizadas para facilitar o acompanhamento da fazenda. | A Fazer |
| Alta | Como usuário, quero que as permissões de acesso sejam respeitadas em todas as telas para visualizar somente as funções disponíveis ao meu perfil. | A Fazer |
| Alta | Como equipe, quero que a documentação e os diagramas estejam alinhados à versão atual do sistema. | A Fazer |
| Média | Como usuário, quero que a interface seja revisada para melhorar organização, legibilidade e adaptação em diferentes tamanhos de tela. | A Fazer |
| Média | Como equipe, quero revisar o Product Backlog e o Kanban após os testes para registrar o resultado da Sprint. | A Fazer |
| Baixa | Como usuário, quero pequenos ajustes visuais nas telas para manter maior consistência entre os módulos. | Backlog |

---

## 4. Critérios de aceite da Sprint 4

### História 1 — Revisão dos principais fluxos

A história será considerada concluída quando o login funcionar corretamente, a navegação entre os módulos principais não apresentar erros e os botões de acesso aos recursos executarem suas respectivas ações.

### História 2 — Organização das informações

A história será considerada concluída quando as informações apresentadas nas telas de Dashboard, Mapa Agrícola, Clima, Irrigação, Sensores, Operações, Recursos, Histórico e Relatórios estiverem organizadas e legíveis.

### História 3 — Permissões de acesso

A história será considerada concluída quando o Gerente possuir acesso às funções administrativas, o Administrador possuir acesso às funções operacionais previstas e o Funcionário visualizar apenas os recursos destinados ao seu perfil.

### História 4 — Atualização da documentação

A história será considerada concluída quando README, diagramas e documentos do projeto apresentarem o mesmo nome, funcionalidades e estrutura existentes na versão atual do ARM.

### História 5 — Revisão da interface

A história será considerada concluída quando as principais telas forem verificadas em diferentes tamanhos de janela e não apresentarem problemas relevantes de organização, sobreposição ou leitura.

### História 6 — Atualização do Backlog e Kanban

A história será considerada concluída quando as tarefas concluídas forem movidas para **Concluído**, as tarefas em andamento forem posicionadas corretamente e o Product Backlog estiver atualizado com as prioridades revisadas.

### História 7 — Ajustes visuais

A história será considerada concluída quando os ajustes definidos durante a revisão forem aplicados sem prejudicar a navegação ou o funcionamento das demais funcionalidades.

---

## 5. Planejamento da Sprint 4

A Sprint 4 terá como foco principal a **validação, correção e consolidação do sistema**, evitando a inclusão de novas funcionalidades de grande porte. A prioridade será garantir que os recursos já desenvolvidos estejam funcionando de forma consistente e que o material entregue esteja alinhado ao estado atual do projeto.

A ordem de execução será:

**Alta prioridade:** validação dos fluxos principais, permissões de acesso, revisão das funcionalidades e atualização da documentação.

**Média prioridade:** revisão da interface, organização das informações e ajustes de usabilidade.

**Baixa prioridade:** melhorias exclusivamente visuais que não sejam necessárias para o funcionamento ou para a entrega.

---

## 6. Atualização do Kanban

### Backlog

- Ajustes visuais de baixa prioridade.

### A Fazer

- Validar os principais fluxos do sistema.
- Revisar as permissões dos perfis.
- Conferir os módulos principais.
- Atualizar a documentação e os diagramas.
- Revisar a interface em diferentes tamanhos de tela.
- Revisar o Product Backlog.

### Em Desenvolvimento

- Primeira tarefa da Sprint 4 selecionada para execução.

### Em Testes

- Funcionalidades concluídas durante a Sprint aguardando validação.

### Concluído

- Funcionalidades já entregues durante o desenvolvimento anterior, incluindo usuários, funcionários, recursos, vinculações, dashboard, mapa agrícola, clima, irrigação, sensores, operações, alertas, histórico e relatórios.

---

## 7. Resultado esperado da Sprint 4

Ao final da Sprint 4, o ARM deverá apresentar seus principais fluxos revisados, as permissões de acesso verificadas, a documentação atualizada e o Product Backlog organizado de acordo com as prioridades das próximas entregas da disciplina. O Kanban deverá representar fielmente o andamento das tarefas e os itens concluídos deverão estar devidamente registrados.
