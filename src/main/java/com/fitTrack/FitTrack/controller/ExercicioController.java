package com.fitTrack.FitTrack.controller;

import com.fitTrack.FitTrack.model.Exercicio;
import com.fitTrack.FitTrack.repository.ExercicioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ExercicioController {

    private final ExercicioRepository repository;

    public ExercicioController(ExercicioRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/cadastrar-exercicio")
    public String cadastrarExercicio(HttpSession session) {

        if (session.getAttribute("usuarioId") == null ||
            !"PERSONAL".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        return "cadastrar-exercicio";
    }

    @PostMapping("/cadastrar-exercicio")
    public String salvarExercicio(
            @RequestParam String nome,
            @RequestParam String descricao,
            HttpSession session,
            Model model) {

        if (session.getAttribute("usuarioId") == null ||
            !"PERSONAL".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        if (nome.isBlank()) {
            model.addAttribute("erro", "Informe o nome do exercício.");
            return "cadastrar-exercicio";
        }

        Exercicio exercicio = new Exercicio();
        exercicio.setNome(nome);
        exercicio.setDescricao(descricao);

        repository.save(exercicio);

        model.addAttribute("sucesso", "Exercício cadastrado com sucesso!");
        return "cadastrar-exercicio";
    }
}