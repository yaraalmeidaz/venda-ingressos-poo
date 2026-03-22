package venda_ingresso.entities;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import venda_ingresso.exceptions.QuantidadeInvalidaException;

// R01 - a classe implementa serializable para poder ser gravada em arquivo .ser
// sem isso, o ObjectOutputStream lancaria NotSerializableException
public class Ingresso implements Serializable {

    // R01 - serialVersionUID garante compatibilidade entre versoes da classe
    // se mudar a classe sem atualizar esse numero, a desserializacao falha
    private static final long serialVersionUID = 1L;

    private int codigo;
    private String nome;
    private String setor;
    private double valor;
    private int quantidade;
    private double valorTotal;
    private String dataHora;

    // M04 / M07 - guarda o nome da thread que processou a compra desse ingresso
    // transient = esse campo NAO e incluido na serializacao
    // motivo: Thread nao e Serializable e o nome da thread so faz sentido em tempo de execucao,
    // nao tem utilidade depois que o programa fechou e os dados foram para o arquivo
    // por isso ao desserializar esse campo vai aparecer como null - isso e esperado
    private transient String threadOrigem;

    public Ingresso() {
    }

    // R08 - o setter de quantidade valida a regra de negocio:
    // quantidade invalida (<= 0) lanca excecao customizada
    public void setQuantidade(int quantidade) {
        if (quantidade <= 0) {
            // lanca excecao de dominio em vez de deixar dado invalido entrar
            throw new QuantidadeInvalidaException("a quantidade deve ser maior que zero. valor informado: " + quantidade);
        }
        this.quantidade = quantidade;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getSetor() {
        return setor;
    }

    public void setSetor(String setor) {
        this.setor = setor;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public String getDataHora() {
        return dataHora;
    }

    // recebe LocalDateTime e formata internamente - mantem a logica original
    public void setDataHora(LocalDateTime dataHora) {
        DateTimeFormatter formatterData = DateTimeFormatter.ofPattern("dd/MM/uuuu");
        DateTimeFormatter formatterHora = DateTimeFormatter.ofPattern("HH:mm:ss");
        this.dataHora = formatterData.format(dataHora) + " " + formatterHora.format(dataHora);
    }

    @Override
    public int hashCode() {
        int hash = 5;
        hash = 17 * hash + this.codigo;
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (getClass() != obj.getClass()) return false;
        final Ingresso other = (Ingresso) obj;
        return this.codigo == other.codigo;
    }

    @Override
    public String toString() {
        return "ingresso{codigo=" + codigo + ", nome=" + nome +
               ", setor=" + setor + ", qtd=" + quantidade +
               ", valor=" + valor + ", total=" + valorTotal +
               ", dataHora=" + dataHora + ", thread=" + threadOrigem + "}";
    }

    public String getThreadOrigem() {
        return threadOrigem;
    }

    public void setThreadOrigem(String threadOrigem) {
        this.threadOrigem = threadOrigem;
    }
}
