package br.com.giovanni.projetotg.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Produto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String nome;
    private Double valor;
    @ManyToOne
    @JoinColumn(nullable = false)
    private Mercado mercado;
    @ManyToOne
    private Usuario usuario;
    @OneToMany(mappedBy = "produto")
    private List<Voto> votos;
    private long totalCorreto;
    private long totalIncorreto;
    @Column(nullable = false)
    private Instant vistoEm;
    @Column(nullable = false, updatable = false)
    private Instant criadoEm;
    private Instant editadoEm;
    @Version
    private long version;

    public Produto() {
        this.votos = new ArrayList<>();
    }

    public Produto(String nome, Double valor, Mercado mercado, Usuario usuario, Instant vistoEm, Instant criadoEm) {
        this.nome = nome;
        this.valor = valor;
        this.mercado = mercado;
        this.usuario = usuario;
        this.votos = new ArrayList<>();
        this.vistoEm = vistoEm;
        this.criadoEm = criadoEm;
    }

    public long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Double getValor() {
        return valor;
    }

    public Mercado getMercado() {
        return mercado;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public long getTotalCorreto() {
        return totalCorreto;
    }

    public long getTotalIncorreto() {
        return totalIncorreto;
    }

    public void setTotalCorreto(long totalCorreto) {
        this.totalCorreto = totalCorreto;
    }

    public void setTotalIncorreto(long totalIncorreto) {
        this.totalIncorreto = totalIncorreto;
    }

    public Instant getVistoEm() {
        return vistoEm;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getEditadoEm() {
        return editadoEm;
    }

    public void setVistoEm(Instant vistoEm) {
        this.vistoEm = vistoEm;
    }

    public void setEditadoEm(Instant editadoEm) {
        this.editadoEm = editadoEm;
    }
}
