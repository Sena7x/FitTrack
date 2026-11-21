
package com.fitTrack.FitTrack.repository;

import com.fitTrack.FitTrack.model.Treino;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TreinoRepository extends JpaRepository<Treino, Long> {

    List<Treino> findByAlunoIdOrderByDataDesc(Long alunoId);

}
