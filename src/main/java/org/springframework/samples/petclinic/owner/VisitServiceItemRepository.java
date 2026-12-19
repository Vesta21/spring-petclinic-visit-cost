package org.springframework.samples.petclinic.owner;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VisitServiceItemRepository extends JpaRepository<VisitServiceItem, Integer> {

	List<VisitServiceItem> findByVisitId(Integer visitId);

}
