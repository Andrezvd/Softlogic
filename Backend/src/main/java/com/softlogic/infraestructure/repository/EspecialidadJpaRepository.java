package com.softlogic.infraestructure.repository;

import com.softlogic.infraestructure.db.EspecialidadEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EspecialidadJpaRepository extends JpaRepository<EspecialidadEntity, Long> {
}
