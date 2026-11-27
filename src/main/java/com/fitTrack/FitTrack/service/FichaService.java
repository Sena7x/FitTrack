package com.fitTrack.FitTrack.service;

import com.fitTrack.FitTrack.model.Ficha;
import com.fitTrack.FitTrack.model.Usuario;
import com.fitTrack.FitTrack.model.Exercicio;
import com.fitTrack.FitTrack.repository.FichaRepository;
import com.fitTrack.FitTrack.repository.UsuarioRepository;
import com.fitTrack.FitTrack.repository.ExercicioRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class FichaService {

    private final FichaRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final ExercicioRepository exercicioRepository;

    public FichaService(
            FichaRepository repository,
            UsuarioRepository usuarioRepository,
            ExercicioRepository exercicioRepository) {

        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
        this.exercicioRepository = exercicioRepository;
    }

    public List<Ficha> listarPorPersonal(Long personalId) {
        return repository.findByPersonalId(personalId);
    }

    public List<Ficha> listarPorAluno(Long alunoId) {
        return repository.findByAlunoId(alunoId);
    }

    public void criarFicha(String nome, Long alunoId, Long personalId) {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe o nome da ficha.");
        }

        Usuario personal = usuarioRepository.findById(personalId).orElse(null);
        Usuario aluno = usuarioRepository.findById(alunoId).orElse(null);

        if (personal == null || !"PERSONAL".equals(personal.getTipoConta())) {
            throw new SecurityException("Personal inválido.");
        }

        if (aluno == null ||
                !"ALUNO".equals(aluno.getTipoConta()) ||
                aluno.getPersonal() == null ||
                !aluno.getPersonal().getId().equals(personalId)) {

            throw new IllegalArgumentException("Aluno inválido.");
        }

        Ficha ficha = new Ficha();
        ficha.setNome(nome);
        ficha.setDataCriacao(LocalDate.now());
        ficha.setPersonal(personal);
        ficha.setAluno(aluno);

        repository.save(ficha);
    }

    public Ficha buscarFicha(Long id, Long personalId) {

        Ficha ficha = repository.findById(id).orElse(null);

        if (ficha == null ||
                ficha.getPersonal() == null ||
                !ficha.getPersonal().getId().equals(personalId)) {

            throw new SecurityException("Ficha inválida.");
        }

        return ficha;
    }

    @Transactional
    public void adicionarExercicio(Long id, String nome,
                                   Long personalId) {

        Ficha ficha = buscarFicha(id, personalId);

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe o nome do exercício.");
        }

        nome = nome.trim();

        for (Exercicio existente : ficha.getExercicios()) {
            if (nome.equalsIgnoreCase(existente.getNome())) {
                throw new IllegalArgumentException("Exercício já adicionado à ficha.");
            }
        }

        Exercicio exercicio = exercicioRepository
                .findFirstByNomeIgnoreCase(nome).orElse(null);

        if (exercicio == null) {
            exercicio = new Exercicio();
            exercicio.setNome(nome);
            exercicio = exercicioRepository.save(exercicio);
        }

        ficha.getExercicios().add(exercicio);
        repository.save(ficha);
    }
}

