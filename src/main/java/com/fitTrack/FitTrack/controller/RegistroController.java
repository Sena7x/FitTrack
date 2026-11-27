
package com.fitTrack.FitTrack.controller;

import com.fitTrack.FitTrack.model.Registro;
import com.fitTrack.FitTrack.service.RegistroService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegistroController {

    private final RegistroService service;

    public RegistroController(RegistroService service) {
        this.service = service;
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

        Long alunoId = (Long) session.getAttribute("usuarioId");

        try {
            Registro registro = service.prepararRegistro(
                    treinoId, exercicioId, alunoId);

            model.addAttribute("treino", registro.getTreino());
            model.addAttribute("exercicio", registro.getExercicio());

            return "registrar-exercicio";

        } catch (IllegalArgumentException e) {
            return "redirect:/painel";
        }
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

        Long alunoId = (Long) session.getAttribute("usuarioId");

        try {
            Long proximoExercicioId = service.salvarRegistro(
                    treinoId,
                    exercicioId,
                    series,
                    repeticoes,
                    carga,
                    observacao,
                    alunoId);

            if (proximoExercicioId != null) {
                return "redirect:/registrar-exercicio?treinoId="
                        + treinoId + "&exercicioId=" + proximoExercicioId;
            }

            return "redirect:/painel?exercicioRegistrado=true";

        } catch (IllegalArgumentException e) {
            return "redirect:/painel";
        }
    }
}
