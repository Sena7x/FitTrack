
package com.fitTrack.FitTrack.service;

import com.fitTrack.FitTrack.model.Registro;
import com.fitTrack.FitTrack.model.Treino;
import com.fitTrack.FitTrack.model.Exercicio;

import com.fitTrack.FitTrack.repository.RegistroRepository;
import com.fitTrack.FitTrack.repository.TreinoRepository;
import com.fitTrack.FitTrack.repository.ExercicioRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RegistroService {

    private final RegistroRepository registroRepository;
    private final TreinoRepository treinoRepository;
    private final ExercicioRepository exercicioRepository;

    public RegistroService(
            RegistroRepository registroRepository,
            TreinoRepository treinoRepository,
            ExercicioRepository exercicioRepository) {

        this.registroRepository = registroRepository;
        this.treinoRepository = treinoRepository;
        this.exercicioRepository = exercicioRepository;
    }

    @Transactional(readOnly = true)
    public Registro prepararRegistro(Long treinoId, Long exercicioId,
                                     Long alunoId) {

        Treino treino = treinoRepository.findById(treinoId).orElse(null);
        Exercicio exercicio = exercicioRepository.findById(exercicioId).orElse(null);

        if (treino == null || exercicio == null ||
                treino.getAluno() == null ||
                !treino.getAluno().getId().equals(alunoId) ||
                treino.getFicha() == null ||
                !treino.getFicha().getExercicios().contains(exercicio)) {

            throw new IllegalArgumentException("Registro inválido.");
        }

        Registro registro = new Registro();
        registro.setTreino(treino);
        registro.setExercicio(exercicio);

        return registro;
    }

    @Transactional
    public Long salvarRegistro(
            Long treinoId,
            Long exercicioId,
            int series,
            int repeticoes,
            Double carga,
            String observacao,
            Long alunoId) {

        Registro registro = prepararRegistro(treinoId, exercicioId, alunoId);

        if (series < 1 || repeticoes < 1 ||
                carga == null || !Double.isFinite(carga) || carga < 0) {

            throw new IllegalArgumentException("Dados inválidos.");
        }

        List<Registro> registros = registroRepository.findByTreinoId(treinoId);

        for (Registro existente : registros) {

            if (existente.getExercicio().getId().equals(exercicioId)) {
                throw new IllegalArgumentException("Exercício já registrado.");
            }
        }

        registro.setSeries(series);
        registro.setRepeticoes(repeticoes);
        registro.setCarga(carga);
        registro.setObservacao(observacao);

        registroRepository.save(registro);

        registros = registroRepository.findByTreinoId(treinoId);

        for (Exercicio exercicio : registro.getTreino().getFicha().getExercicios()) {

            boolean registrado = false;

            for (Registro existente : registros) {

                if (existente.getExercicio().getId().equals(exercicio.getId())) {
                    registrado = true;
                    break;
                }
            }

            if (!registrado) {
                return exercicio.getId();
            }
        }

        return null;
    }
}

