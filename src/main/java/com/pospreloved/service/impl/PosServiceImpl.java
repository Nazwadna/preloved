package com.pospreloved.service.impl;

import com.pospreloved.entity.*;
import com.pospreloved.repository.ItemRepository;
import com.pospreloved.repository.TransactionRepository;
import com.pospreloved.repository.UserRepository;
import com.pospreloved.service.PosService;
import com.pospreloved.service.dto.TransactionLineRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class PosServiceImpl implements PosService {

    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final TransactionRepository transactionRepository;

    @Autowired
    public PosServiceImpl(UserRepository userRepository, ItemRepository itemRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional
    public TransactionHeader checkout(Long userId, List<TransactionLineRequest> lines, BigDecimal payment) {
        if (lines == null || lines.isEmpty()) throw new IllegalArgumentException("Cart is empty");
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<TransactionDetail> details = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (TransactionLineRequest line : lines) {
            if (line.getQty() <= 0) throw new IllegalArgumentException("Quantity must be > 0");
            Item item = itemRepository.findById(line.getItemId())
                    .orElseThrow(() -> new IllegalArgumentException("Item not found: " + line.getItemId()));
            if (item.getStatus() == ItemStatus.SOLD) {
                throw new IllegalStateException("Item already SOLD: " + item.getName());
            }
            // Preloved: unique item, enforce qty == 1
            if (line.getQty() != 1) {
                throw new IllegalArgumentException("Preloved items are unique; quantity must be 1 for: " + item.getName());
            }

            BigDecimal price = item.getPrice();
            BigDecimal subtotal = price.multiply(BigDecimal.valueOf(line.getQty())).setScale(2, RoundingMode.HALF_UP);

            TransactionDetail d = new TransactionDetail();
            d.setItem(item);
            d.setQty(line.getQty());
            d.setPrice(price);
            d.setSubtotal(subtotal);
            details.add(d);

            total = total.add(subtotal);
        }

        if (payment == null || payment.compareTo(total) < 0) {
            throw new IllegalArgumentException("Payment is insufficient");
        }

        TransactionHeader header = new TransactionHeader();
        header.setInvoiceNumber(generateInvoiceNumber());
        header.setDateTime(LocalDateTime.now());
        header.setTotal(total);
        header.setPayment(payment.setScale(2, RoundingMode.HALF_UP));
        header.setChangeAmount(payment.subtract(total).setScale(2, RoundingMode.HALF_UP));
        header.setUser(user);

        for (TransactionDetail d : details) {
            header.addDetail(d);
        }

        // Persist header + details cascade
        TransactionHeader saved = transactionRepository.save(header);

        // Mark items as SOLD
        for (TransactionDetail d : saved.getDetails()) {
            Item item = d.getItem();
            item.setStatus(ItemStatus.SOLD);
            itemRepository.save(item);
        }

        return saved;
    }

    private String generateInvoiceNumber() {
        String date = LocalDate.now().toString().replace("-", ""); // YYYYMMDD
        Random rnd = new Random();
        for (int i = 0; i < 5; i++) {
            String seq = String.format("%04d", rnd.nextInt(10000));
            String inv = "INV-" + date + "-" + seq;
            if (!transactionRepository.findByInvoice(inv).isPresent()) return inv;
        }
        return "INV-" + date + "-" + System.currentTimeMillis() % 10000;
    }
}
