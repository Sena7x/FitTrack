
package com.fitTrack.FitTrack.service;

import com.fitTrack.FitTrack.model.Acompanhamento;
import com.fitTrack.FitTrack.model.Usuario;
import com.fitTrack.FitTrack.model.Treino;

import com.fitTrack.FitTrack.repository.AcompanhamentoRepository;
import com.fitTrack.FitTrack.repository.UsuarioRepository;
import com.fitTrack.FitTrack.repository.TreinoRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AcompanhamentoService {

    private final AcompanhamentoRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final TreinoRepository treinoRepository;

    public AcompanhamentoService(
            AcompanhamentoRepository repository,
            UsuarioRepository usuarioRepository,
            TreinoRepository treinoRepository) {

        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
        this.treinoRepository = treinoRepository;
    }

    public void registrar(Long personalId, Long alunoId,
                          Long treinoId, String observacao) {

        if (observacao == null || observacao.isBlank()) {
            throw new IllegalArgumentException("Informe uma observação.");
        }

        Usuario personal = usuarioRepository.findById(personalId).orElse(null);
        Usuario aluno = usuarioRepository.findById(alunoId).orElse(null);

        if (personal == null ||
                !"PERSONAL".equals(personal.getTipoConta())) {
            throw new IllegalArgumentException("Personal inválido.");
        }

        if (aluno == null ||
                !"ALUNO".equals(aluno.getTipoConta()) ||
                aluno.getPersonal() == null ||
                !aluno.getPersonal().getId().equals(personalId)) {
            throw new IllegalArgumentException("Aluno inválido.");
        }

        Treino treino = null;

        if (treinoId != null) {

            treino = treinoRepository.findById(treinoId).orElse(null);

            if (treino == null ||
                    treino.getAluno() == null ||
                    !treino.getAluno().getId().equals(alunoId)) {
                throw new IllegalArgumentException("Treino inválido.");
            }
        }

        Acompanhamento acompanhamento = new Acompanhamento();

        acompanhamento.setPersonal(personal);
        acompanhamento.setAluno(aluno);
        acompanhamento.setTreino(treino);
        acompanhamento.setObservacao(observacao);
        acompanhamento.setData(LocalDate.now());

        repository.save(acompanhamento);
    }

    public List<Acompanhamento> listarPorAluno(Long alunoId) {
        return repository.findByAlunoIdOrderByDataDesc(alunoId);
    }

    public List<Acompanhamento> listarPorPersonal(Long personalId) {
        return repository.findByPersonalIdOrderByDataDesc(personalId);
    }
}
