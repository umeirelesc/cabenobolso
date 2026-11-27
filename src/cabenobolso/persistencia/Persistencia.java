package cabenobolso.persistencia;

import java.io.File;

import cabenobolso.modelo.Planejamento;

// Contrato de salvar/carregar. O controlador só conhece essa interface,
// então dá pra trocar o jeito de salvar sem mexer no resto.
public interface Persistencia {

    void salvar(Planejamento planejamento, File arquivo) throws PersistenciaException;

    Planejamento carregar(File arquivo) throws PersistenciaException;
}
