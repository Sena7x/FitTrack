
package com.fitTrack.FitTrack.repository;

import com.fitTrack.FitTrack.model.Acompanhamento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AcompanhamentoRepository extends JpaRepository<Acompanhamento, Long> {

    List<Acompanhamento> findByAlunoIdOrderByDataDesc(Long alunoId);

    List<Acompanhamento> findByPersonalIdOrderByDataDesc(Long personalId);
}
