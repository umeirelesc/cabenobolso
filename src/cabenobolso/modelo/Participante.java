package cabenobolso.modelo;

import java.io.Serializable;

public class Participante implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int codigo; // o código não muda depois de cadastrado
    private String nome;
    private long orcamento;   // em centavos

    public Participante(int codigo, String nome, long orcamento) throws RegraNegocioException {
        if (codigo <= 0) {
            throw new RegraNegocioException("O código do participante deve ser um número maior que zero.");
        }
        validarNome(nome);
        validarOrcamento(orcamento);
        this.codigo = codigo;
        this.nome = nome.trim();
        this.orcamento = orcamento;
    }

    public static void validarNome(String nome) throws RegraNegocioException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new RegraNegocioException("O nome do participante é obrigatório.");
        }
    }

    public static void validarOrcamento(long orcamento) throws RegraNegocioException {
        if (orcamento < 0) {
            throw new RegraNegocioException("O orçamento não pode ser negativo.");
        }
    }

    public int getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) throws RegraNegocioException {
        validarNome(nome);
        this.nome = nome.trim();
    }

    public long getOrcamento() {
        return orcamento;
    }

    public void setOrcamento(long orcamento) throws RegraNegocioException {
        validarOrcamento(orcamento);
        this.orcamento = orcamento;
    }

    @Override
    public String toString() {
        return codigo + " - " + nome;
    }
}
