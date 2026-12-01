# Instalação e execução

## Pré-requisitos

- Windows 10 ou 11 para seguir os comandos abaixo.
- JDK 21 instalado.
- Maven 3.9 ou superior, ou Maven instalado junto ao NetBeans.
- Navegador atualizado.
- Acesso à internet para a integração meteorológica.

## Localizar a pasta

O `pom.xml` fica na pasta `ARM`. Abra o CMD e acesse o diretório do projeto:

```cmd
cd /d "C:\Users\PROGRAMAÇÃO\Desktop\LUCAS\2 bimestre\final\ARM"
```

Se o projeto estiver em outro local, substitua o caminho pelo diretório que contém o `pom.xml`.

## Configurar Java e variáveis

```cmd
set "JAVA_HOME=C:\Program Files\Java\jdk-21"
set "PATH=%JAVA_HOME%\bin;%PATH%"
set "ARM_WEATHER_LATITUDE=-25.09"
set "ARM_WEATHER_LONGITUDE=-50.17"
set "ARM_WEATHER_LOCATION=Ponta Grossa - PR"
set "ARM_WEATHER_ENABLED=true"
set "ARM_IOT_API_KEY=DEFINA_UMA_CHAVE_PRIVADA"
```

Substitua `DEFINA_UMA_CHAVE_PRIVADA` por uma chave longa e privada, especialmente quando for testar o recebimento de dados IoT. Não use a chave de exemplo em produção e não grave segredos em arquivos versionados.

## Compatibilidade HTTPS no Windows com inspeção do Kaspersky

Em um ambiente Windows no qual o Kaspersky realiza inspeção HTTPS, o certificado apresentado à aplicação pode ser emitido pela autoridade certificadora local do antivírus. Nesse cenário específico, foi utilizada a seguinte configuração para o processo Java:

```cmd
set "JAVA_TOOL_OPTIONS=-Djavax.net.ssl.trustStore=NONE -Djavax.net.ssl.trustStoreType=Windows-ROOT -Djavax.net.ssl.trustStoreProvider=SunMSCAPI"
```

Essa opção faz o Java utilizar o repositório de certificados raiz do Windows. Ela não desativa a validação de certificados. Em servidores Linux ou outros ambientes, não copie essa configuração: use o repositório de certificados confiáveis próprio do sistema operacional/contêiner.

## Executar os testes

Com o terminal posicionado na pasta que contém o `pom.xml`:

```cmd
mvn clean test
```

Para realizar uma validação completa do ciclo Maven, incluindo verificação e empacotamento:

```cmd
mvn clean verify
```

Se o comando `mvn` não for reconhecido e o Maven do NetBeans estiver instalado no caminho utilizado no desenvolvimento:

```cmd
"C:\Program Files\NetBeans-22\netbeans\java\maven\bin\mvn.cmd" clean test
```

## Iniciar a aplicação

```cmd
mvn spring-boot:run
```

Ou, usando o Maven do NetBeans:

```cmd
"C:\Program Files\NetBeans-22\netbeans\java\maven\bin\mvn.cmd" spring-boot:run
```

Aguarde a mensagem `Started ArmApplication` e abra:

```text
http://localhost:8080
```

Mantenha o CMD aberto durante a utilização. Para encerrar o servidor, pressione `Ctrl + C`.

## Banco de dados local

A aplicação utiliza H2 em arquivo, com os dados locais armazenados no diretório `arm-data`. Não apague esse diretório enquanto quiser preservar os registros do ambiente de desenvolvimento.

Os testes automatizados usam H2 em memória, de forma isolada, e não apagam nem substituem os dados de `arm-data`.

## Acesso inicial

Quando a inicialização do banco cria a primeira conta de gerente, o acesso local utilizado no ambiente acadêmico é:

- Perfil: Gerente
- E-mail: `gerente@fazenda.local`
- Senha inicial: `123456`

Altere a senha antes de qualquer uso fora do ambiente local de demonstração. Se a conta já tiver sido modificada ou o banco já possuir usuários, utilize as credenciais cadastradas no próprio sistema.

## Problemas comuns

### Porta 8080 ocupada

Verifique se já existe outra instância do ARM em execução. Encerre a instância anterior com `Ctrl + C` antes de iniciar outra.

### Clima indisponível

Confira se `ARM_WEATHER_ENABLED=true`, se há acesso à internet e se o Java consegue validar a cadeia do certificado HTTPS. Em computadores com inspeção HTTPS do Kaspersky, consulte a seção de compatibilidade acima.

### Falha de autenticação na API IoT

Confira se o valor configurado em `ARM_IOT_API_KEY` corresponde exatamente ao valor enviado no cabeçalho `X-ARM-IOT-KEY` da requisição.
