
package com.fitTrack.FitTrack.repository;

import com.fitTrack.FitTrack.model.Registro;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RegistroRepository extends JpaRepository<Registro, Long> {

    List<Registro> findByTreinoId(Long treinoId);

}
