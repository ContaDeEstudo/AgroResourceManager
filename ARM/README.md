# ARM — Agro Resource Manager

Sistema web de apoio à gestão de recursos e funcionários da Fazenda Boa Colheita, cenário agrícola utilizado no projeto. A aplicação foi desenvolvida com Java e Spring Boot, com interface web integrada ao backend por API REST.

## Tecnologias

| Tecnologia | Utilização |
|---|---|
| Java 21 | Linguagem e ambiente de execução |
| Spring Boot 3.5.4 | Estrutura principal da aplicação |
| Spring Web | Endpoints e comunicação HTTP/REST |
| Spring Security | Autenticação e autorização por perfil |
| Spring Data JPA / Hibernate | Persistência e mapeamento objeto-relacional |
| H2 2.3.232 | Banco de dados local em arquivo e banco em memória nos testes |
| Maven | Dependências, compilação, testes e empacotamento |
| HTML, CSS e JavaScript | Interface web |
| Open-Meteo | Consulta de dados meteorológicos |
| GitHub Actions | Execução automatizada de testes e validação do build |

O workflow de CI está localizado em `.github/workflows/ci.yml`, na raiz do repositório. Ele executa `mvn clean verify` dentro desta pasta (`ARM`) e publica o JAR gerado como artefato da execução. A automação implementada é somente CI; não há pipeline de CD nem deploy automático.

## Funcionalidades principais

### Acesso e perfis

O sistema trabalha com três perfis:

- **Gerente:** administração geral do sistema e gerenciamento de usuários e recursos.
- **Administrador:** gerenciamento operacional permitido pelo perfil, incluindo funcionários e recursos.
- **Funcionário:** acesso às informações e funcionalidades disponibilizadas para sua atuação.

As permissões são verificadas no backend; a interface não é o único mecanismo de controle de acesso.

### Gestão de pessoas e recursos

- Cadastro e gerenciamento de usuários e funcionários.
- Cadastro e consulta de máquinas, veículos e equipamentos agrícolas.
- Vinculação de um recurso a um funcionário responsável.
- Atualização da situação do recurso, como disponível, em manutenção ou fora de serviço.
- Consulta de históricos e informações administrativas disponíveis no sistema.

### Módulos de apoio agrícola

A aplicação reúne telas de acompanhamento agrícola, clima, sensores, irrigação, operações, alertas e relatórios. A disponibilidade e o conteúdo apresentado por cada módulo dependem dos dados cadastrados e das integrações configuradas no ambiente.

### Clima

A integração com a Open-Meteo consulta condições meteorológicas e previsão para as coordenadas configuradas. A atualização automática está configurada para ocorrer a cada 15 minutos, com uma tentativa inicial aproximadamente 10 segundos após a inicialização. Também há opção de atualização manual.

Se uma consulta externa falhar, a aplicação mantém os últimos dados persistidos em vez de substituí-los por uma resposta incompleta.

### IoT

Existe um endpoint protegido por chave de integração para receber leituras de sensores. O endpoint e um exemplo de payload estão descritos em [`docs/INTEGRACOES.md`](docs/INTEGRACOES.md). A integração foi validada por testes automatizados; isso não significa que um dispositivo físico esteja instalado ou conectado à propriedade.

## Requisitos para execução local

- JDK 21.
- Maven 3.9 ou superior (ou Maven disponibilizado pela instalação do NetBeans).
- Acesso à internet para consultar a Open-Meteo.

O banco local H2 é criado/aberto em arquivo no diretório `arm-data`. Os testes utilizam H2 em memória e não dependem dos registros locais.

## Executar no Windows (CMD)

Abra o CMD e execute, ajustando apenas se a pasta do projeto estiver em outro local:

```cmd
cd /d "C:\Users\PROGRAMAÇÃO\Desktop\LUCAS\2 bimestre\final\ARM"
set "JAVA_HOME=C:\Program Files\Java\jdk-21"
set "PATH=%JAVA_HOME%\bin;%PATH%"
set "ARM_WEATHER_LATITUDE=-25.09"
set "ARM_WEATHER_LONGITUDE=-50.17"
set "ARM_WEATHER_LOCATION=Ponta Grossa - PR"
set "ARM_WEATHER_ENABLED=true"
set "ARM_IOT_API_KEY=DEFINA_UMA_CHAVE_PRIVADA"
mvn clean test
mvn spring-boot:run
```

Se o Maven não estiver no `PATH`, use o Maven incluído no NetBeans:

```cmd
"C:\Program Files\NetBeans-22\netbeans\java\maven\bin\mvn.cmd" clean test
"C:\Program Files\NetBeans-22\netbeans\java\maven\bin\mvn.cmd" spring-boot:run
```

Em computadores Windows nos quais o Kaspersky inspeciona conexões HTTPS e substitui o certificado apresentado pelo servidor, foi necessário configurar o Java para utilizar o repositório de certificados do Windows. Essa configuração é específica para esse cenário:

```cmd
set "JAVA_TOOL_OPTIONS=-Djavax.net.ssl.trustStore=NONE -Djavax.net.ssl.trustStoreType=Windows-ROOT -Djavax.net.ssl.trustStoreProvider=SunMSCAPI"
```

Não desative a validação TLS/SSL. Em ambientes Linux ou de hospedagem, utilize o repositório de certificados confiáveis fornecido pelo próprio ambiente, sem copiar essa configuração específica do Windows.

A aplicação estará disponível em:

```text
http://localhost:8080
```

Mantenha o terminal aberto enquanto utiliza a aplicação. Para encerrar, pressione `Ctrl + C`.

## Acesso inicial local

O ambiente local possui uma conta inicial de gerente utilizada para a primeira entrada, quando a inicialização do banco cria esse usuário:

- Perfil: Gerente
- E-mail: `gerente@fazenda.local`
- Senha inicial: `123456`

Altere a senha inicial antes de qualquer uso fora da demonstração acadêmica. Não utilize essa credencial em ambientes públicos.

## Executar testes e gerar o pacote

```cmd
mvn clean test
```

Para validar também o empacotamento Maven:

```cmd
mvn clean verify
```

O JAR executável é gerado em `target/` após a etapa de package/repackage do Spring Boot.

## Persistência local

A aplicação utiliza banco H2 em arquivo no diretório `arm-data`. Preserve esse diretório quando precisar manter os dados locais. Não o envie ao GitHub: ele é dado de ambiente, não parte do código-fonte. Os testes automatizados utilizam banco H2 em memória separado.

## Documentação complementar

- [Arquitetura e módulos](docs/ARQUITETURA_E_MODULOS.md)
- [Instalação e execução](docs/INSTALACAO_E_EXECUCAO.md)
- [Manual do usuário](docs/MANUAL_DO_USUARIO.md)
- [Integrações](docs/INTEGRACOES.md)
- [Testes e qualidade](docs/TESTES_E_QUALIDADE.md)
- [Integração contínua (CI) com GitHub Actions](docs/CI_CD.md)
- [Evolução e próximos passos](docs/ROADMAP.md)
