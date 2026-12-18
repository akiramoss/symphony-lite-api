package com.symphony.symphony_lite_api.repository;

import com.symphony.symphony_lite_api.model.Instrument;
import com.symphony.symphony_lite_api.model.Space;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface SpaceRepository extends JpaRepository<Space, Long>, JpaSpecificationExecutor<Space> {

    @Query("SELECT DISTINCT s FROM Space s JOIN s.openPositions p WHERE p.instrument IN :instruments")
    List<Space> findWithOpenPositionFor(Collection<Instrument> instruments);
}
