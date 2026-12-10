package com.gym.gymmanagementsys.subscription;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    boolean existsByMemberId(Long memberId);

    boolean existsByMemberIdAndStatusAndEndDateGreaterThanEqual(Long memberId, String status, LocalDate date);
}