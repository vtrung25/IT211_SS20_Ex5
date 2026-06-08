package com.example.b5.init;

import com.example.b5.entity.Concert;
import com.example.b5.entity.FanAccount;
import com.example.b5.entity.TicketCategory;
import com.example.b5.repository.ConcertRepository;
import com.example.b5.repository.FanAccountRepository;
import com.example.b5.repository.TicketCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final FanAccountRepository fanAccountRepository;
    private final ConcertRepository concertRepository;
    private final TicketCategoryRepository ticketCategoryRepository;

    @Override
    public void run(String... args) {
        if (fanAccountRepository.count() == 0) {
            fanAccountRepository.save(FanAccount.builder()
                    .email("fan@blackpink.com").password("123456").fullName("Blink").role("ROLE_FAN").build());

            Concert bornPink = concertRepository.save(Concert.builder()
                    .name("BORN PINK HANOI").showDate(LocalDateTime.now().plusDays(30)).location("My Dinh").build());

            ticketCategoryRepository.save(TicketCategory.builder().name("VVIP").price(9800000.0).remainingQuantity(10).concert(bornPink).build());
            ticketCategoryRepository.save(TicketCategory.builder().name("VIP").price(6800000.0).remainingQuantity(50).concert(bornPink).build());
            ticketCategoryRepository.save(TicketCategory.builder().name("SOLD OUT TICKET").price(1200000.0).remainingQuantity(0).concert(bornPink).build());
        }
    }
}