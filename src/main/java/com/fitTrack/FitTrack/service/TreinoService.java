
package com.fitTrack.FitTrack.service;

import com.fitTrack.FitTrack.model.Treino;
import com.fitTrack.FitTrack.model.Ficha;
import com.fitTrack.FitTrack.model.Usuario;
import com.fitTrack.FitTrack.model.Registro;

import com.fitTrack.FitTrack.repository.TreinoRepository;
import com.fitTrack.FitTrack.repository.FichaRepository;
import com.fitTrack.FitTrack.repository.UsuarioRepository;
import com.fitTrack.FitTrack.repository.RegistroRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class TreinoService {

    private final TreinoRepository treinoRepository;
    private final FichaRepository fichaRepository;
    private final UsuarioRepository usuarioRepository;
    private final RegistroRepository registroRepository;

    public TreinoService(
            TreinoRepository treinoRepository,
            FichaRepository fichaRepository,
            UsuarioRepository usuarioRepository,
            RegistroRepository registroRepository) {

        this.treinoRepository = treinoRepository;
        this.fichaRepository = fichaRepository;
        this.usuarioRepository = usuarioRepository;
        this.registroRepository = registroRepository;
    }

    @Transactional
    public Treino registrarTreino(Long fichaId, Long alunoId) {

        Usuario aluno = usuarioRepository.findById(alunoId).orElse(null);
        Ficha ficha = fichaRepository.findById(fichaId).orElse(null);

        if (aluno == null || ficha == null ||
                ficha.getAluno() == null ||
                !alunoId.equals(ficha.getAluno().getId())) {

            throw new IllegalArgumentException("Ficha inválida.");
        }

        Treino treino = new Treino();
        treino.setData(LocalDate.now());
        treino.setAluno(aluno);
        treino.setFicha(ficha);

        if (ficha.getExercicios() != null) {
            ficha.getExercicios().size();
        }

        return treinoRepository.save(treino);
    }

    public List<Treino> listarTreinos(Long alunoId) {
        return treinoRepository.findByAlunoIdOrderByDataDesc(alunoId);
    }

    public Map<Long, List<Registro>> listarRegistros(List<Treino> treinos) {

        Map<Long, List<Registro>> registrosPorTreino = new HashMap<>();

        for (Treino treino : treinos) {
            registrosPorTreino.put(
                    treino.getId(),
                    registroRepository.findByTreinoId(treino.getId()));
        }

        return registrosPorTreino;
    }
}
