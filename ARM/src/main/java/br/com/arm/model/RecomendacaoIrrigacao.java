package br.com.arm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "recomendacoes_irrigacao")
public class RecomendacaoIrrigacao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 40)
    private String talhao;
    @Column(nullable = false, length = 60)
    private String cultura;
    @Column(nullable = false)
    private int umidadeSolo;
    @Column(nullable = false)
    private int limite;
    @Column(nullable = false, length = 20)
    private String lamina;
    @Column(nullable = false, length = 20)
    private String duracao;
    @Column(nullable = false, length = 255)
    private String motivo;
    @Column(nullable = false, length = 20)
    private String status;

    public RecomendacaoIrrigacao() {}
    public Long getId() { return id; }
    public String getTalhao() { return talhao; }
    public void setTalhao(String talhao) { this.talhao = talhao; }
    public String getCultura() { return cultura; }
    public void setCultura(String cultura) { this.cultura = cultura; }
    public int getUmidadeSolo() { return umidadeSolo; }
    public void setUmidadeSolo(int umidadeSolo) { this.umidadeSolo = umidadeSolo; }
    public int getLimite() { return limite; }
    public void setLimite(int limite) { this.limite = limite; }
    public String getLamina() { return lamina; }
    public void setLamina(String lamina) { this.lamina = lamina; }
    public String getDuracao() { return duracao; }
    public void setDuracao(String duracao) { this.duracao = duracao; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
