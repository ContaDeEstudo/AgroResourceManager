package br.com.arm.service;

import br.com.arm.dto.ApiDtos.*;
import br.com.arm.model.*;
import br.com.arm.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AgriculturaService {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final TalhaoRepository talhoes;
    private final SensorRepository sensores;
    private final ClimaAtualRepository clima;
    private final PrevisaoClimaticaRepository previsoes;
    private final RecomendacaoIrrigacaoRepository irrigacoes;
    private final AlertaRepository alertas;
    private final HistoricoAgricolaRepository historicoAgricola;
    private final HistoricoService historico;

    public AgriculturaService(TalhaoRepository talhoes, SensorRepository sensores,
                              ClimaAtualRepository clima, PrevisaoClimaticaRepository previsoes,
                              RecomendacaoIrrigacaoRepository irrigacoes, AlertaRepository alertas,
                              HistoricoAgricolaRepository historicoAgricola, HistoricoService historico) {
        this.talhoes = talhoes;
        this.sensores = sensores;
        this.clima = clima;
        this.previsoes = previsoes;
        this.irrigacoes = irrigacoes;
        this.alertas = alertas;
        this.historicoAgricola = historicoAgricola;
        this.historico = historico;
    }

    @Transactional(readOnly = true)
    public SmartFarmingDto consultar() {
        return montarResposta();
    }

    @Transactional
    public SmartFarmingDto atualizarLeituras(String actorEmail) {
        LocalDateTime now = LocalDateTime.now();
        for (Sensor sensor : sensores.findAllByOrderByIdAsc()) {
            variarLeitura(sensor);
            sensor.setUltimaLeitura(now);
            if (sensor.getSolo() > 0 && sensor.getArea() != null) {
                talhoes.findByNomeIgnoreCase(sensor.getArea()).ifPresent(talhao -> {
                    talhao.setUmidadeSolo(sensor.getSolo());
                    irrigacoes.findAllByOrderByIdAsc().stream()
                            .filter(item -> item.getTalhao().equalsIgnoreCase(talhao.getNome()))
                            .findFirst().ifPresent(item -> {
                                item.setUmidadeSolo(sensor.getSolo());
                                if (!"Programada".equals(item.getStatus())) {
                                    if (sensor.getSolo() < item.getLimite() - 8) item.setStatus("Urgente");
                                    else if (sensor.getSolo() < item.getLimite()) item.setStatus("Recomendada");
                                    else item.setStatus("Aguardar");
                                }
                                talhao.setIrrigacao(item.getStatus());
                                irrigacoes.save(item);
                            });
                    talhoes.save(talhao);
                    if ("Móvel".equals(sensor.getTipo()) || "Solo".equals(sensor.getTipo())) {
                        registrarHistoricoAgricola(talhao, sensor, "Leitura de sensor atualizada");
                    }
                });
            }
            sensores.save(sensor);
        }
        sensores.findById("WM-01").ifPresent(estacao -> clima.findAll().stream().findFirst().ifPresent(atual -> {
            atual.setAtualizadoEm(now);
            atual.setTemperatura(estacao.getTemperatura());
            atual.setSensacao(arredondar(estacao.getTemperatura() + 0.8));
            atual.setUmidade(estacao.getUmidade());
            atual.setVento(estacao.getVento());
            atual.setChuva(estacao.getChuva());
            clima.save(atual);
        }));
        historico.registrar(actorEmail, "Sensores e telemetria", "Leituras atualizadas", null);
        return montarResposta();
    }

    @Transactional
    public SmartFarmingDto programarIrrigacao(String actorEmail) {
        int count = 0;
        for (RecomendacaoIrrigacao recomendacao : irrigacoes.findAllByOrderByIdAsc()) {
            if ("Recomendada".equals(recomendacao.getStatus()) || "Urgente".equals(recomendacao.getStatus())) {
                recomendacao.setStatus("Programada");
                irrigacoes.save(recomendacao);
                talhoes.findByNomeIgnoreCase(recomendacao.getTalhao()).ifPresent(talhao -> {
                    talhao.setIrrigacao("Programada");
                    talhoes.save(talhao);
                    HistoricoAgricola registro = new HistoricoAgricola();
                    registro.setDataHora(LocalDateTime.now());
                    registro.setTalhao(talhao.getNome());
                    registro.setCultura(talhao.getCultura());
                    registro.setUmidadeSolo(talhao.getUmidadeSolo() + "%");
                    registro.setChuva("—");
                    registro.setNdvi(String.format(java.util.Locale.forLanguageTag("pt-BR"), "%.2f", talhao.getNdvi()));
                    registro.setIrrigacao("Programada");
                    registro.setEvento("Irrigação programada");
                    historicoAgricola.save(registro);
                });
                count++;
            }
        }
        historico.registrar(actorEmail, "Irrigação", "Programadas " + count + " recomendações", null);
        return montarResposta();
    }

    @Transactional
    public SmartFarmingDto marcarInformativosComoVistos() {
        List<Alerta> informativos = alertas.findAllByVisualizadoFalseOrderByCriadoEmDesc().stream()
                .filter(a -> "Informativo".equals(a.getNivel())).toList();
        informativos.forEach(a -> a.setVisualizado(true));
        alertas.saveAll(informativos);
        return montarResposta();
    }

    private void variarLeitura(Sensor sensor) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (sensor.getTemperatura() != 0) sensor.setTemperatura(arredondar(sensor.getTemperatura() + random.nextDouble(-0.4, 0.41)));
        if (sensor.getUmidade() != 0) sensor.setUmidade(limitar(sensor.getUmidade() + random.nextInt(-2, 3), 30, 90));
        if (sensor.getSolo() != 0) sensor.setSolo(limitar(sensor.getSolo() + random.nextInt(-2, 3), 25, 85));
        if (sensor.getPh() != 0) sensor.setPh(arredondar(sensor.getPh() + random.nextDouble(-0.05, 0.051)));
        if (sensor.getLuminosidade() != 0) sensor.setLuminosidade(limitar(sensor.getLuminosidade() + random.nextInt(-3, 4), 0, 100));
        if (sensor.getVento() != 0) sensor.setVento(Math.max(0, arredondar(sensor.getVento() + random.nextDouble(-0.7, 0.71))));
        if (sensor.getChuva() != 0) sensor.setChuva(Math.max(0, arredondar(sensor.getChuva() + random.nextDouble(-0.2, 0.21))));
        if (sensor.getSinal() != 0) sensor.setSinal(limitar(sensor.getSinal() + random.nextInt(-1, 2), 85, 100));
    }

    private void registrarHistoricoAgricola(Talhao talhao, Sensor sensor, String evento) {
        HistoricoAgricola registro = new HistoricoAgricola();
        registro.setDataHora(LocalDateTime.now());
        registro.setTalhao(talhao.getNome());
        registro.setCultura(talhao.getCultura());
        registro.setUmidadeSolo(talhao.getUmidadeSolo() + "%");
        registro.setChuva(String.format(java.util.Locale.forLanguageTag("pt-BR"), "%.1f mm", sensor.getChuva()));
        registro.setNdvi(String.format(java.util.Locale.forLanguageTag("pt-BR"), "%.2f", talhao.getNdvi()));
        registro.setIrrigacao(talhao.getIrrigacao());
        registro.setEvento(evento);
        historicoAgricola.save(registro);
    }

    private SmartFarmingDto montarResposta() {
        List<TalhaoDto> fieldRows = talhoes.findAll().stream().map(t -> new TalhaoDto(
                t.getId(), t.getNome(), t.getCultura(), t.getArea(), t.getUmidadeSolo(),
                t.getSaudeCultura(), t.getIrrigacao(), valorOuTraco(t.getSensores()), t.getNdvi())).toList();

        List<SensorDto> sensorRows = sensores.findAllByOrderByIdAsc().stream().map(s -> new SensorDto(
                s.getId(), s.getNome(), valorOuTraco(s.getRobotId()), valorOuTraco(s.getEquipamento()),
                s.getStatus(), s.getTemperatura(), s.getUmidade(), s.getSolo(), s.getPh(),
                s.getLuminosidade(), s.getVento(), s.getChuva(), s.getSinal(),
                s.getUltimaLeitura() == null ? "—" : s.getUltimaLeitura().format(DATE_TIME),
                valorOuTraco(s.getArea()), s.getTipo())).toList();

        ClimaAtual current = clima.findAll().stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Dados climáticos não inicializados."));
        WeatherDto weather = new WeatherDto(current.getAtualizadoEm().format(DATE_TIME), current.getTemperatura(),
                current.getSensacao(), current.getUmidade(), current.getVento(), current.getChuva(),
                current.getPressao(), current.getIndiceUv(), current.getVisibilidade());

        List<ForecastDto> forecastRows = previsoes.findAllByOrderByOrdemAsc().stream().map(p -> new ForecastDto(
                p.getDia(), p.getIcone(), p.getMinima(), p.getMaxima(), p.getProbabilidadeChuva(), p.getVento())).toList();
        List<IrrigationDto> irrigationRows = irrigacoes.findAllByOrderByIdAsc().stream().map(i -> new IrrigationDto(
                i.getId(), i.getTalhao(), i.getCultura(), i.getUmidadeSolo(), i.getLimite(),
                i.getLamina(), i.getDuracao(), i.getMotivo(), i.getStatus())).toList();
        List<AlertDto> alertRows = alertas.findAllByVisualizadoFalseOrderByCriadoEmDesc().stream().map(a -> new AlertDto(
                a.getId(), a.getTipo(), a.getTitulo(), a.getDetalhe(), a.getNivel(), a.getCriadoEm().format(TIME))).toList();
        List<AgriHistoryDto> agriculturalHistory = historicoAgricola.findTop100ByOrderByDataHoraDesc().stream()
                .map(h -> new AgriHistoryDto(h.getDataHora().format(DATE_TIME), h.getTalhao(), h.getCultura(),
                        h.getUmidadeSolo(), h.getChuva(), h.getNdvi(), h.getIrrigacao(), h.getEvento())).toList();
        return new SmartFarmingDto(fieldRows, sensorRows, weather, forecastRows, irrigationRows, alertRows, agriculturalHistory);
    }

    private static int limitar(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }
    private static double arredondar(double value) { return Math.round(value * 10.0) / 10.0; }
    private static String valorOuTraco(String value) { return value == null || value.isBlank() ? "—" : value; }
}
