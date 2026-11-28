package br.com.arm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "historico_agricola")
public class HistoricoAgricola {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private LocalDateTime dataHora;
    @Column(nullable = false, length = 40)
    private String talhao;
    @Column(nullable = false, length = 60)
    private String cultura;
    @Column(nullable = false, length = 20)
    private String umidadeSolo;
    @Column(nullable = false, length = 20)
    private String chuva;
    @Column(nullable = false, length = 20)
    private String ndvi;
    @Column(nullable = false, length = 20)
    private String irrigacao;
    @Column(nullable = false, length = 140)
    private String evento;

    public HistoricoAgricola() {}
    public Long getId() { return id; }
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
    public String getTalhao() { return talhao; }
    public void setTalhao(String talhao) { this.talhao = talhao; }
    public String getCultura() { return cultura; }
    public void setCultura(String cultura) { this.cultura = cultura; }
    public String getUmidadeSolo() { return umidadeSolo; }
    public void setUmidadeSolo(String umidadeSolo) { this.umidadeSolo = umidadeSolo; }
    public String getChuva() { return chuva; }
    public void setChuva(String chuva) { this.chuva = chuva; }
    public String getNdvi() { return ndvi; }
    public void setNdvi(String ndvi) { this.ndvi = ndvi; }
    public String getIrrigacao() { return irrigacao; }
    public void setIrrigacao(String irrigacao) { this.irrigacao = irrigacao; }
    public String getEvento() { return evento; }
    public void setEvento(String evento) { this.evento = evento; }
}
