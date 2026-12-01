# Arquitetura e módulos do ARM

## Visão geral

O Agro Resource Manager utiliza uma arquitetura web cliente-servidor. O navegador carrega a interface disponibilizada pelo próprio Spring Boot e realiza chamadas HTTP para os endpoints REST da aplicação.

```text
Navegador
   │
   │ Interface web (HTML, CSS e JavaScript)
   ▼
Aplicação Spring Boot
   ├── Spring Security: autenticação e autorização
   ├── Controllers: entrada das requisições HTTP
   ├── Services: regras de negócio e integrações
   ├── Repositories: acesso aos dados via Spring Data JPA
   └── Hibernate / JPA
          │
          ▼
       Banco H2

Serviços externos:
   ├── Open-Meteo: consulta meteorológica
   └── Dispositivos/gateway IoT: envio de leituras autenticadas
```

## Camadas

- **Interface:** página web estática servida pelo Spring Boot. Concentra navegação, formulários, tabelas e visualização das informações.
- **Segurança:** Spring Security protege as rotas e aplica as permissões associadas à sessão e ao perfil do usuário.
- **Controllers:** recebem requisições HTTP, validam a entrada e direcionam o processamento para os serviços.
- **Services:** concentram regras de negócio, coordenação de operações e comunicação com serviços externos.
- **Repositories:** abstraem consultas e persistência por meio de Spring Data JPA.
- **Persistência:** Hibernate implementa o mapeamento objeto-relacional para o banco H2.

## Perfis de acesso

| Perfil | Responsabilidade geral |
|---|---|
| Gerente | Administração geral, gestão de usuários, funcionários e recursos. |
| Administrador | Gestão operacional de funcionários e recursos, respeitando as permissões do perfil. |
| Funcionário | Consulta das informações e funcionalidades relacionadas ao próprio trabalho e aos recursos atribuídos. |

A autorização deve ser aplicada no backend. Ocultar uma opção na interface não substitui a verificação de permissão na API.

## Módulos funcionais

### Usuários e funcionários

Gerenciam as contas de acesso e os dados dos colaboradores. As operações disponíveis variam conforme o perfil autenticado.

### Recursos

Organizam máquinas, veículos e equipamentos agrícolas, com dados de identificação e situação operacional. Entre os estados utilizados estão disponível, em manutenção e fora de serviço.

### Vinculações

Relacionam um funcionário a um recurso, permitindo acompanhar a responsabilidade pelo equipamento e consultar o histórico de movimentações associado.

### Dashboard e histórico

Apresentam informações resumidas e registros que auxiliam o acompanhamento das atividades e das alterações realizadas no sistema.

### Clima

O serviço `OpenMeteoService` consulta a API externa Open-Meteo. A atualização automática utiliza um intervalo configurado de 900.000 milissegundos (15 minutos), após um atraso inicial configurado de 10.000 milissegundos.

### Sensores e IoT

O sistema disponibiliza uma rota de ingestão de leituras autenticada por uma chave compartilhada. O recebimento foi coberto por teste automatizado. A comunicação com um dispositivo físico depende da configuração e conexão desse dispositivo ou de um gateway compatível.

## Persistência

No ambiente local, os dados ficam em um banco H2 em arquivo, no diretório `arm-data`. O perfil de testes utiliza outro banco H2 em memória (`armtest`), isolado dos dados utilizados durante a execução normal.

O diretório de dados locais deve ser preservado em backups próprios e excluído do versionamento Git.

## Limites da arquitetura atual

- O banco H2 em arquivo é adequado ao desenvolvimento e à demonstração local. Para operação multiusuário em produção, deve ser avaliada uma base de dados de produção e uma estratégia de migração de esquema.
- A integração IoT fornece o ponto de entrada para telemetria, mas não comprova por si só a instalação de sensores físicos.
- A disponibilidade da consulta meteorológica depende de acesso à internet e da validação TLS do ambiente de execução.
