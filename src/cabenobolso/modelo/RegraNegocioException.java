package cabenobolso.modelo;

// Lançada quando alguma regra do planejamento é violada (campo vazio, valor inválido, código repetido...)
public class RegraNegocioException extends Exception {

    private static final long serialVersionUID = 1L;

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
