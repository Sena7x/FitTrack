
package com.fitTrack.FitTrack.controller;

import com.fitTrack.FitTrack.model.Treino;
import com.fitTrack.FitTrack.model.Ficha;
import com.fitTrack.FitTrack.service.TreinoService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class TreinoController {

    private final TreinoService service;

    public TreinoController(TreinoService service) {
        this.service = service;
    }

    @PostMapping("/registrar-treino")
    public String registrarTreino(
            @RequestParam Long fichaId,
            HttpSession session) {

        if (session.getAttribute("usuarioId") == null ||
                !"ALUNO".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/painel";
        }

        Long alunoId = (Long) session.getAttribute("usuarioId");

        try {
            Treino treino = service.registrarTreino(fichaId, alunoId);

            Ficha ficha = treino.getFicha();

            if (ficha.getExercicios() == null ||
                    ficha.getExercicios().isEmpty()) {
                return "redirect:/painel?registrado=true";
            }

            return "redirect:/registrar-exercicio?treinoId=" + treino.getId()
                    + "&exercicioId=" + ficha.getExercicios().iterator().next().getId();

        } catch (IllegalArgumentException e) {
            return "redirect:/painel";
        }
    }

    @GetMapping("/meus-treinos")
    public String meusTreinos(HttpSession session, Model model) {

        if (session.getAttribute("usuarioId") == null ||
                !"ALUNO".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        Long alunoId = (Long) session.getAttribute("usuarioId");

        List<Treino> treinos = service.listarTreinos(alunoId);

        model.addAttribute("treinos", treinos);
        model.addAttribute("registrosPorTreino",
                service.listarRegistros(treinos));

        return "meus-treinos";
    }
}
