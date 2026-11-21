
package com.fitTrack.FitTrack.controller;

import com.fitTrack.FitTrack.repository.RegistroRepository;
import org.springframework.stereotype.Controller;
import com.fitTrack.FitTrack.model.Treino;
import com.fitTrack.FitTrack.model.Exercicio;
import com.fitTrack.FitTrack.repository.TreinoRepository;
import com.fitTrack.FitTrack.repository.ExercicioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.fitTrack.FitTrack.model.Registro;
import org.springframework.web.bind.annotation.PostMapping;
import java.util.Objects;

@Controller
public class RegistroController {

    private final RegistroRepository registroRepository;
    private final TreinoRepository treinoRepository;
    private final ExercicioRepository exercicioRepository;

    public RegistroController(
            RegistroRepository registroRepository,
            TreinoRepository treinoRepository,
            ExercicioRepository exercicioRepository) {

        this.registroRepository = registroRepository;
        this.treinoRepository = treinoRepository;
        this.exercicioRepository = exercicioRepository;
    }

    @GetMapping("/registrar-exercicio")
    public String abrirRegistro(
            @RequestParam Long treinoId,
            @RequestParam Long exercicioId,
            HttpSession session,
            Model model) {

        if (session.getAttribute("usuarioId") == null ||
                !"ALUNO".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        Treino treino = treinoRepository.findById(treinoId).orElse(null);
        Exercicio exercicio = exercicioRepository.findById(exercicioId).orElse(null);

        if (treino == null || exercicio == null ||
                treino.getAluno() == null ||
                !treino.getAluno().getId().equals(session.getAttribute("usuarioId")) ||
                treino.getFicha() == null ||
                !treino.getFicha().getExercicios().contains(exercicio)) {
            return "redirect:/painel";
        }

        model.addAttribute("treino", treino);
        model.addAttribute("exercicio", exercicio);

        return "registrar-exercicio";
    }

    @PostMapping("/registrar-exercicio")
    public String salvarRegistro(
            @RequestParam Long treinoId,
            @RequestParam Long exercicioId,
            @RequestParam int series,
            @RequestParam int repeticoes,
            @RequestParam Double carga,
            @RequestParam(required = false) String observacao,
            HttpSession session) {

        if (session.getAttribute("usuarioId") == null ||
                !"ALUNO".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        Treino treino = treinoRepository.findById(treinoId).orElse(null);
        Exercicio exercicio = exercicioRepository.findById(exercicioId).orElse(null);

        if (treino == null || exercicio == null ||
                treino.getAluno() == null ||
                !treino.getAluno().getId().equals(session.getAttribute("usuarioId")) ||
                treino.getFicha() == null ||
                !treino.getFicha().getExercicios().contains(exercicio)) {
            return "redirect:/painel";
        }

        if (series < 1 || repeticoes < 1 || carga == null || carga < 0) {
            return "redirect:/painel";
        }

        Registro registro = new Registro();
        registro.setTreino(treino);
        registro.setExercicio(exercicio);
        registro.setSeries(series);
        registro.setRepeticoes(repeticoes);
        registro.setCarga(carga);
        registro.setObservacao(observacao);

        registroRepository.save(registro);

        return "redirect:/painel?exercicioRegistrado=true";
    }

}
