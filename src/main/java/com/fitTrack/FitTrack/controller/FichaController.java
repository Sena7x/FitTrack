
package com.fitTrack.FitTrack.controller;

import com.fitTrack.FitTrack.repository.FichaRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import com.fitTrack.FitTrack.model.Ficha;
import com.fitTrack.FitTrack.model.Usuario;
import com.fitTrack.FitTrack.repository.UsuarioRepository;
import java.time.LocalDate;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.fitTrack.FitTrack.model.Exercicio;
import com.fitTrack.FitTrack.repository.ExercicioRepository;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class FichaController {

    private final FichaRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final ExercicioRepository exercicioRepository;

    public FichaController(
            FichaRepository repository,
            UsuarioRepository usuarioRepository,
            ExercicioRepository exercicioRepository) {

        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
        this.exercicioRepository = exercicioRepository;
    }

    @GetMapping("/minhas-fichas")
    public String minhasFichas(HttpSession session, Model model) {

        if (session.getAttribute("usuarioId") == null ||
                !"PERSONAL".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        Long personalId = (Long) session.getAttribute("usuarioId");

        model.addAttribute("fichas",
                repository.findByPersonalId(personalId));

        return "minhas-fichas";
    }

    @GetMapping("/criar-ficha")
    public String criarFicha(HttpSession session, Model model) {

        if (session.getAttribute("usuarioId") == null ||
                !"PERSONAL".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        Long personalId = (Long) session.getAttribute("usuarioId");

        model.addAttribute("alunos",
                usuarioRepository.findByPersonalIdAndTipoConta(personalId, "ALUNO"));

        return "criar-ficha";

    }

    @PostMapping("/criar-ficha")
    public String salvarFicha(
            @RequestParam String nome,
            @RequestParam String descricao,
            @RequestParam Long alunoId,
            HttpSession session,
            Model model) {

        if (session.getAttribute("usuarioId") == null ||
                !"PERSONAL".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        if (nome.isBlank()) {
            model.addAttribute("erro", "Informe o nome da ficha.");
            return "criar-ficha";
        }

        Long personalId = (Long) session.getAttribute("usuarioId");
        Usuario personal = usuarioRepository.findById(personalId).orElse(null);

        if (personal == null || !"PERSONAL".equals(personal.getTipoConta())) {
            return "redirect:/login";
        }
        Usuario aluno = usuarioRepository.findById(alunoId).orElse(null);

        if (aluno == null ||
                !"ALUNO".equals(aluno.getTipoConta()) ||
                aluno.getPersonal() == null ||
                !aluno.getPersonal().getId().equals(personalId)) {

            return "redirect:/criar-ficha";
        }

        Ficha ficha = new Ficha();
        ficha.setNome(nome);
        ficha.setDescricao(descricao);
        ficha.setDataCriacao(LocalDate.now());
        ficha.setPersonal(personal);
        ficha.setAluno(aluno);

        repository.save(ficha);

        model.addAttribute("sucesso", "Ficha cadastrada com sucesso!");
        return "criar-ficha";
    }

    @GetMapping("/adicionar-exercicio/{id}")
    public String adicionarExercicio(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        if (session.getAttribute("usuarioId") == null ||
                !"PERSONAL".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        Long personalId = (Long) session.getAttribute("usuarioId");

        Ficha ficha = repository.findById(id).orElse(null);

        if (ficha == null ||
                !ficha.getPersonal().getId().equals(personalId)) {
            return "redirect:/minhas-fichas";
        }

        model.addAttribute("ficha", ficha);
        model.addAttribute("exercicios", exercicioRepository.findAll());

        return "adicionar-exercicio";
    }

    @PostMapping("/adicionar-exercicio/{id}")
    public String adicionarExercicio(
            @PathVariable Long id,
            @RequestParam Long exercicioId,
            HttpSession session,
            Model model) {

        if (session.getAttribute("usuarioId") == null ||
                !"PERSONAL".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        Ficha ficha = repository.findById(id).orElse(null);
        Exercicio exercicio = exercicioRepository.findById(exercicioId).orElse(null);

        if (ficha == null ||
                !ficha.getPersonal().getId().equals(session.getAttribute("usuarioId"))) {
            return "redirect:/minhas-fichas";
        }

        if (exercicio == null) {
            return "redirect:/adicionar-exercicio/" + id;
        }

        if (!ficha.getExercicios().contains(exercicio)) {
            ficha.getExercicios().add(exercicio);
            repository.save(ficha);
        }

        return "redirect:/minhas-fichas";
    }

}
