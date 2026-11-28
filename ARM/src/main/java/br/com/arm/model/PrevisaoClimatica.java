package br.com.arm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "previsoes_climaticas")
public class PrevisaoClimatica {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 20)
    private String dia;
    @Column(nullable = false, length = 10)
    private String icone;
    @Column(nullable = false)
    private int minima;
    @Column(nullable = false)
    private int maxima;
    @Column(nullable = false)
    private int probabilidadeChuva;
    @Column(nullable = false)
    private int vento;
    @Column(nullable = false)
    private int ordem;

    public PrevisaoClimatica() {}
    public Long getId() { return id; }
    public String getDia() { return dia; }
    public void setDia(String dia) { this.dia = dia; }
    public String getIcone() { return icone; }
    public void setIcone(String icone) { this.icone = icone; }
    public int getMinima() { return minima; }
    public void setMinima(int minima) { this.minima = minima; }
    public int getMaxima() { return maxima; }
    public void setMaxima(int maxima) { this.maxima = maxima; }
    public int getProbabilidadeChuva() { return probabilidadeChuva; }
    public void setProbabilidadeChuva(int probabilidadeChuva) { this.probabilidadeChuva = probabilidadeChuva; }
    public int getVento() { return vento; }
    public void setVento(int vento) { this.vento = vento; }
    public int getOrdem() { return ordem; }
    public void setOrdem(int ordem) { this.ordem = ordem; }
}
