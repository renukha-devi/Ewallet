package com.ewallet.repository;
import com.ewallet.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserIdOrderByDateDescTimeDesc(Long userId);
    List<Transaction> findAllByOrderByDateDescTimeDesc();
}
