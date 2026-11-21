
package com.fitTrack.FitTrack.controller;

import com.fitTrack.FitTrack.repository.TreinoRepository;
import com.fitTrack.FitTrack.repository.FichaRepository;
import com.fitTrack.FitTrack.repository.UsuarioRepository;
import org.springframework.stereotype.Controller;
import com.fitTrack.FitTrack.model.Treino;
import com.fitTrack.FitTrack.model.Ficha;
import com.fitTrack.FitTrack.model.Usuario;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import java.util.List;
import com.fitTrack.FitTrack.model.Registro;
import com.fitTrack.FitTrack.repository.RegistroRepository;
import java.util.Map;
import java.util.HashMap;

@Controller
public class TreinoController {

    private final TreinoRepository treinoRepository;
    private final FichaRepository fichaRepository;
    private final UsuarioRepository usuarioRepository;
    private final RegistroRepository registroRepository;

    public TreinoController(
            TreinoRepository treinoRepository,
            FichaRepository fichaRepository,
            UsuarioRepository usuarioRepository,
            RegistroRepository registroRepository) {

        this.treinoRepository = treinoRepository;
        this.fichaRepository = fichaRepository;
        this.usuarioRepository = usuarioRepository;
        this.registroRepository = registroRepository;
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

        Usuario aluno = usuarioRepository.findById(alunoId).orElse(null);
        Ficha ficha = fichaRepository.findById(fichaId).orElse(null);

        if (aluno == null || ficha == null ||
                ficha.getAluno() == null ||
                !alunoId.equals(ficha.getAluno().getId())) {
            return "redirect:/painel";
        }

        Treino treino = new Treino();
        treino.setData(LocalDate.now());
        treino.setAluno(aluno);
        treino.setFicha(ficha);

        treinoRepository.save(treino);

        if (ficha.getExercicios() == null || ficha.getExercicios().isEmpty()) {
            return "redirect:/painel?registrado=true";
        }

        return "redirect:/registrar-exercicio?treinoId=" + treino.getId()
                + "&exercicioId=" + ficha.getExercicios().iterator().next().getId();

    }

    @GetMapping("/meus-treinos")
    public String meusTreinos(HttpSession session, Model model) {

        if (session.getAttribute("usuarioId") == null ||
                !"ALUNO".equals(session.getAttribute("tipoConta"))) {
            return "redirect:/login";
        }

        Long alunoId = (Long) session.getAttribute("usuarioId");

        List<Treino> treinos = treinoRepository.findByAlunoIdOrderByDataDesc(alunoId);

        Map<Long, List<Registro>> registrosPorTreino = new HashMap<>();

        for (Treino treino : treinos) {
            registrosPorTreino.put(
                    treino.getId(),
                    registroRepository.findByTreinoId(treino.getId()));
        }

        model.addAttribute("treinos", treinos);
        model.addAttribute("registrosPorTreino", registrosPorTreino);

        return "meus-treinos";

    }

}
