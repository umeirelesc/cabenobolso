package cabenobolso.persistencia;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.StreamCorruptedException;

import cabenobolso.modelo.Planejamento;

// Salva o planejamento inteiro com serialização de objetos.
// Como o planejamento é gravado como um objeto só, as despesas continuam apontando
// para os mesmos objetos Participante quando o arquivo é lido de volta (não duplica).
public class ArquivoPersistencia implements Persistencia {

    @Override
    public void salvar(Planejamento planejamento, File arquivo) throws PersistenciaException {
        if (arquivo == null) {
            throw new PersistenciaException("Nenhum arquivo foi escolhido.");
        }
        // try-with-resources fecha o fluxo mesmo se der erro
        try (ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(arquivo))) {
            saida.writeObject(planejamento);
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível salvar o arquivo: " + e.getMessage(), e);
        }
    }

    @Override
    public Planejamento carregar(File arquivo) throws PersistenciaException {
        if (arquivo == null || !arquivo.exists()) {
            throw new PersistenciaException("Arquivo não encontrado.");
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(arquivo))) {
            Object lido = entrada.readObject();
            if (!(lido instanceof Planejamento)) {
                throw new PersistenciaException("O arquivo não contém um planejamento válido.");
            }
            return (Planejamento) lido;
        } catch (StreamCorruptedException | InvalidClassException | ClassNotFoundException e) {
            throw new PersistenciaException("Arquivo inválido ou de uma versão incompatível do programa.", e);
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao ler o arquivo: " + e.getMessage(), e);
        }
    }
}
