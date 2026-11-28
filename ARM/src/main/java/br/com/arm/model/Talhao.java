package br.com.arm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "talhoes")
public class Talhao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 40)
    private String nome;
    @Column(nullable = false, length = 60)
    private String cultura;
    @Column(nullable = false)
    private double area;
    @Column(nullable = false)
    private int umidadeSolo;
    @Column(nullable = false)
    private int saudeCultura;
    @Column(nullable = false, length = 30)
    private String irrigacao;
    @Column(length = 120)
    private String sensores;
    @Column(nullable = false)
    private double ndvi;

    public Talhao() {}
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCultura() { return cultura; }
    public void setCultura(String cultura) { this.cultura = cultura; }
    public double getArea() { return area; }
    public void setArea(double area) { this.area = area; }
    public int getUmidadeSolo() { return umidadeSolo; }
    public void setUmidadeSolo(int umidadeSolo) { this.umidadeSolo = umidadeSolo; }
    public int getSaudeCultura() { return saudeCultura; }
    public void setSaudeCultura(int saudeCultura) { this.saudeCultura = saudeCultura; }
    public String getIrrigacao() { return irrigacao; }
    public void setIrrigacao(String irrigacao) { this.irrigacao = irrigacao; }
    public String getSensores() { return sensores; }
    public void setSensores(String sensores) { this.sensores = sensores; }
    public double getNdvi() { return ndvi; }
    public void setNdvi(double ndvi) { this.ndvi = ndvi; }
}
