# Integrações externas: Open-Meteo e IoT

## 1. Integração meteorológica — Open-Meteo

O ARM consulta a API de previsão da Open-Meteo para obter condições meteorológicas e previsões associadas às coordenadas configuradas para a propriedade.

- Serviço interno: `OpenMeteoService`.
- Provedor: `https://api.open-meteo.com/v1/forecast`.
- Localização de referência do ambiente acadêmico: Ponta Grossa - PR.
- Coordenadas de referência: latitude `-25.09`, longitude `-50.17`.
- Intervalo automático: 900.000 ms (15 minutos).
- Atraso inicial configurado: 10.000 ms (aproximadamente 10 segundos após a inicialização).
- Atualização manual: disponível pela interface.

### Variáveis de ambiente

| Variável | Exemplo | Finalidade |
|---|---|---|
| `ARM_WEATHER_ENABLED` | `true` | Habilita ou desabilita a integração. |
| `ARM_WEATHER_LATITUDE` | `-25.09` | Latitude consultada. |
| `ARM_WEATHER_LONGITUDE` | `-50.17` | Longitude consultada. |
| `ARM_WEATHER_LOCATION` | `Ponta Grossa - PR` | Nome apresentado para a localização. |
| `ARM_WEATHER_INITIAL_DELAY_MS` | `10000` | Atraso inicial da tarefa agendada. |
| `ARM_WEATHER_REFRESH_INTERVAL_MS` | `900000` | Intervalo entre tentativas automáticas. |

A Open-Meteo não exige chave de API para a consulta utilizada pelo projeto. A disponibilidade dos dados depende do acesso à internet e da resposta do provedor.

### Tratamento de falhas

Quando a consulta externa falha, o serviço registra a ocorrência nos logs e mantém os últimos dados persistidos. Portanto, valores iguais após uma atualização manual não comprovam, isoladamente, que a consulta falhou ou foi bem-sucedida. A confirmação deve considerar o resultado da operação e os logs do serviço.

### Certificados HTTPS no Windows

No computador de desenvolvimento foi identificada inspeção de tráfego HTTPS pelo Kaspersky. Nesse ambiente específico, a aplicação Java passou a consultar o repositório de certificados raiz do Windows utilizando:

```cmd
set "JAVA_TOOL_OPTIONS=-Djavax.net.ssl.trustStore=NONE -Djavax.net.ssl.trustStoreType=Windows-ROOT -Djavax.net.ssl.trustStoreProvider=SunMSCAPI"
```

Essa configuração não desativa a validação TLS. Ela é uma particularidade do ambiente Windows com inspeção HTTPS. Não deve ser copiada automaticamente para outros ambientes, como contêineres Linux.

## 2. Integração IoT — recebimento de leituras

O ARM disponibiliza o endpoint abaixo para receber leituras associadas a um identificador de sensor:

```http
POST /api/iot/sensores/{id}/leituras
```

A rota exige a chave configurada no servidor. O cabeçalho utilizado é:

```http
X-ARM-IOT-KEY: <chave-configurada-no-servidor>
Content-Type: application/json
```

A chave do servidor é configurada pela variável de ambiente `ARM_IOT_API_KEY`, associada à propriedade `arm.iot.api-key`.

### Exemplo de payload utilizado no teste automatizado

```json
{
  "temperature": 24.8,
  "humidity": 66,
  "soil": 58,
  "ph": 6.4,
  "light": 75,
  "wind": 8.2,
  "rain": 0.0,
  "signal": 98,
  "source": "SIMULADOR"
}
```

O exemplo representa uma leitura de teste, não uma medição real coletada na Fazenda Boa Colheita. A aplicação diferencia a origem informada para permitir identificar leituras simuladas e leituras recebidas de dispositivo.

### Exemplo de chamada com cURL

Substitua `CHAVE_PRIVADA` pela mesma chave configurada no ambiente do ARM e ajuste o identificador do sensor:

```bash
curl -X POST "http://localhost:8080/api/iot/sensores/SM-03/leituras" \
  -H "Content-Type: application/json" \
  -H "X-ARM-IOT-KEY: CHAVE_PRIVADA" \
  -d '{"temperature":24.8,"humidity":66,"soil":58,"ph":6.4,"light":75,"wind":8.2,"rain":0.0,"signal":98,"source":"SIMULADOR"}'
```

### Segurança

- Não inclua a chave real em código-fonte, README, commits, prints ou vídeos.
- Armazene a chave em variável de ambiente e nunca a inclua no código-fonte ou no repositório.
- O valor enviado no cabeçalho deve corresponder exatamente ao valor configurado no servidor.
- Para conectar um dispositivo físico, o firmware ou gateway deve enviar o payload no formato aceito e utilizar uma conexão de rede segura.

## 3. Limites da validação atual

A rota IoT foi incluída na suíte de testes automatizados e validada com uma chave de teste e uma leitura simulada. A integração física depende da instalação, configuração e comunicação de um dispositivo ou gateway compatível.
