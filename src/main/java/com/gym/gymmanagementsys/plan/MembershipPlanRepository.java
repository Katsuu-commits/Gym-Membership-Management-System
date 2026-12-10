package com.gym.gymmanagementsys.plan;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, Long> {
    @Query("select distinct p from MembershipPlan p left join fetch p.planBenefits order by p.monthlyPrice")
    List<MembershipPlan> findAllWithBenefits();
}
