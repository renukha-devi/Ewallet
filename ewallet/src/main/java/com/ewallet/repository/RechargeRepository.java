package com.ewallet.repository;
import com.ewallet.model.RechargeAndBill;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RechargeRepository extends JpaRepository<RechargeAndBill, Long> {
    List<RechargeAndBill> findByUserIdOrderByDateDesc(Long userId);
}
